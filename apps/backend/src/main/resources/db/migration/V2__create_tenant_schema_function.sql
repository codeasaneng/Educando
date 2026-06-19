-- =============================================
-- V2__create_tenant_schema_template.sql
-- Cria uma função + procedure para criar schemas
-- por tenant dinamicamente (chamada pelo backend)
-- =============================================

-- Função que cria o schema de um novo tenant
-- É chamada pelo OrganizationService ao criar uma organização
CREATE OR REPLACE FUNCTION create_tenant_schema(p_schema_name TEXT)
RETURNS VOID AS $$
BEGIN
    -- Criar o schema se não existir
    EXECUTE format('CREATE SCHEMA IF NOT EXISTS %I', p_schema_name);

    -- ============================================
    -- UTILIZADORES DA ORGANIZAÇÃO
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.users (
            id              UUID        PRIMARY KEY,
            email           VARCHAR(255) NOT NULL UNIQUE,
            first_name      VARCHAR(100),
            last_name       VARCHAR(100),
            phone           VARCHAR(50),
            avatar_url      VARCHAR(500),
            status          VARCHAR(20)  DEFAULT ''active'' CHECK (status IN (''active'', ''inactive'', ''suspended'')),
            last_login_at   TIMESTAMPTZ,
            created_at      TIMESTAMPTZ  DEFAULT NOW(),
            updated_at      TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name);

    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.user_roles (
            user_id         UUID        NOT NULL REFERENCES %I.users(id) ON DELETE CASCADE,
            role            VARCHAR(50)  NOT NULL CHECK (role IN (''ORG_ADMIN'', ''STAFF'', ''TEACHER'', ''PARENT'', ''STUDENT'')),
            PRIMARY KEY (user_id, role)
        )', p_schema_name, p_schema_name);

    -- ============================================
    -- ALUNOS
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.students (
            id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            user_id         UUID        REFERENCES %I.users(id),
            number          VARCHAR(50),
            first_name      VARCHAR(100) NOT NULL,
            last_name       VARCHAR(100) NOT NULL,
            date_of_birth   DATE,
            gender          VARCHAR(20),
            nif             VARCHAR(20),
            health_notes    TEXT,
            photo_url       VARCHAR(500),
            status          VARCHAR(20)  DEFAULT ''active'' CHECK (status IN (''active'', ''inactive'', ''graduated'', ''transferred'')),
            enrollment_date DATE,
            metadata        JSONB,
            created_at      TIMESTAMPTZ  DEFAULT NOW(),
            updated_at      TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name, p_schema_name);

    EXECUTE format('CREATE INDEX IF NOT EXISTS idx_%s_students_status ON %I.students(status)', replace(p_schema_name, 'tenant_', ''), p_schema_name);

    -- ============================================
    -- PAIS / ENCARREGADOS DE EDUCAÇÃO
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.parents (
            id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            user_id             UUID        NOT NULL REFERENCES %I.users(id),
            nif                 VARCHAR(20),
            address             JSONB,
            is_primary_contact  BOOLEAN     DEFAULT true,
            gdpr_consent        BOOLEAN     DEFAULT false,
            gdpr_consent_date   TIMESTAMPTZ,
            gdpr_consent_ip     INET,
            created_at          TIMESTAMPTZ  DEFAULT NOW(),
            updated_at          TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name, p_schema_name);

    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.student_parents (
            student_id              UUID        NOT NULL REFERENCES %I.students(id) ON DELETE CASCADE,
            parent_id               UUID        NOT NULL REFERENCES %I.parents(id) ON DELETE CASCADE,
            relationship            VARCHAR(50),
            is_authorized_pickup    BOOLEAN     DEFAULT false,
            PRIMARY KEY (student_id, parent_id)
        )', p_schema_name, p_schema_name, p_schema_name);

    -- ============================================
    -- PROFESSORES
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.teachers (
            id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            user_id         UUID        NOT NULL UNIQUE REFERENCES %I.users(id),
            subject         VARCHAR(255),
            qualifications  TEXT,
            created_at      TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name, p_schema_name);

    -- ============================================
    -- TURMAS / GRUPOS
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.class_groups (
            id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            name            VARCHAR(100) NOT NULL,
            academic_year   VARCHAR(20),
            capacity        INT,
            room            VARCHAR(100),
            schedule        JSONB,
            created_at      TIMESTAMPTZ  DEFAULT NOW(),
            updated_at      TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name);

    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.class_group_students (
            class_group_id  UUID        NOT NULL REFERENCES %I.class_groups(id) ON DELETE CASCADE,
            student_id      UUID        NOT NULL REFERENCES %I.students(id) ON DELETE CASCADE,
            enrolled_at     TIMESTAMPTZ  DEFAULT NOW(),
            PRIMARY KEY (class_group_id, student_id)
        )', p_schema_name, p_schema_name, p_schema_name);

    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.class_group_teachers (
            class_group_id  UUID        NOT NULL REFERENCES %I.class_groups(id) ON DELETE CASCADE,
            teacher_id      UUID        NOT NULL REFERENCES %I.teachers(id) ON DELETE CASCADE,
            is_main_teacher BOOLEAN     DEFAULT false,
            PRIMARY KEY (class_group_id, teacher_id)
        )', p_schema_name, p_schema_name, p_schema_name);

    -- ============================================
    -- MENSAGENS / RECADOS
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.messages (
            id                      UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            sender_id               UUID        REFERENCES %I.users(id),
            subject                 VARCHAR(255),
            body                    TEXT        NOT NULL,
            recipients              JSONB       NOT NULL DEFAULT ''[]'',
            requires_acknowledgment BOOLEAN     DEFAULT false,
            sent_at                 TIMESTAMPTZ  DEFAULT NOW(),
            expires_at              TIMESTAMPTZ
        )', p_schema_name, p_schema_name);

    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.message_reads (
            message_id      UUID        NOT NULL REFERENCES %I.messages(id) ON DELETE CASCADE,
            user_id         UUID        NOT NULL REFERENCES %I.users(id) ON DELETE CASCADE,
            read_at         TIMESTAMPTZ  DEFAULT NOW(),
            acknowledged_at TIMESTAMPTZ,
            PRIMARY KEY (message_id, user_id)
        )', p_schema_name, p_schema_name, p_schema_name);

    -- ============================================
    -- EVENTOS
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.events (
            id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            title           VARCHAR(255) NOT NULL,
            description     TEXT,
            start_date      TIMESTAMPTZ  NOT NULL,
            end_date        TIMESTAMPTZ,
            location        VARCHAR(255),
            type            VARCHAR(50),
            is_all_day      BOOLEAN     DEFAULT false,
            audience        JSONB,
            created_by      UUID        REFERENCES %I.users(id),
            created_at      TIMESTAMPTZ  DEFAULT NOW(),
            updated_at      TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name, p_schema_name);

    -- ============================================
    -- PAGAMENTOS
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.payments (
            id                          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            student_id                  UUID        REFERENCES %I.students(id),
            parent_id                   UUID        REFERENCES %I.parents(id),
            description                 VARCHAR(255) NOT NULL,
            amount                      DECIMAL(10,2) NOT NULL,
            currency                    VARCHAR(3)   DEFAULT ''EUR'',
            due_date                    DATE,
            paid_at                     TIMESTAMPTZ,
            status                      VARCHAR(20)  DEFAULT ''pending''
                CHECK (status IN (''pending'', ''paid'', ''overdue'', ''cancelled'', ''refunded'')),
            stripe_payment_intent_id    VARCHAR(255),
            stripe_invoice_id           VARCHAR(255),
            notes                       TEXT,
            created_at                  TIMESTAMPTZ  DEFAULT NOW(),
            updated_at                  TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name, p_schema_name, p_schema_name);

    EXECUTE format('CREATE INDEX IF NOT EXISTS idx_%s_payments_status ON %I.payments(status)', replace(p_schema_name, 'tenant_', ''), p_schema_name);
    EXECUTE format('CREATE INDEX IF NOT EXISTS idx_%s_payments_due ON %I.payments(due_date)', replace(p_schema_name, 'tenant_', ''), p_schema_name);

    -- ============================================
    -- DOCUMENTOS
    -- ============================================
    EXECUTE format('
        CREATE TABLE IF NOT EXISTS %I.documents (
            id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
            name            VARCHAR(255) NOT NULL,
            description     TEXT,
            file_url        VARCHAR(500) NOT NULL,
            file_size       BIGINT,
            mime_type       VARCHAR(100),
            category        VARCHAR(100),
            student_id      UUID        REFERENCES %I.students(id),
            uploaded_by     UUID        REFERENCES %I.users(id),
            is_public       BOOLEAN     DEFAULT false,
            expires_at      TIMESTAMPTZ,
            created_at      TIMESTAMPTZ  DEFAULT NOW()
        )', p_schema_name, p_schema_name, p_schema_name);

    RAISE NOTICE 'Schema de tenant % criado com sucesso.', p_schema_name;
END;
$$ LANGUAGE plpgsql;
