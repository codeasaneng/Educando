-- =============================================
-- V1__create_platform_schema.sql
-- Schema público: tabelas globais da plataforma
-- Cria organizações, planos, módulos, subscrições
-- =============================================

-- Extensões PostgreSQL
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================
-- ORGANIZAÇÕES (Tenants)
-- ============================================
CREATE TABLE IF NOT EXISTS organizations (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    slug            VARCHAR(100) UNIQUE NOT NULL,
    name            VARCHAR(255) NOT NULL,
    type            VARCHAR(50)  NOT NULL,         -- school, kindergarten, academy, club, etc.
    email           VARCHAR(255) NOT NULL,
    phone           VARCHAR(50),
    country         VARCHAR(2)   DEFAULT 'PT',
    timezone        VARCHAR(50)  DEFAULT 'Europe/Lisbon',
    locale          VARCHAR(10)  DEFAULT 'pt',
    address         JSONB,
    branding        JSONB,                         -- {primaryColor, logo, favicon, font}
    settings        JSONB,                         -- {academicYearStart, academicYearEnd, currency}
    schema_name     VARCHAR(100) UNIQUE NOT NULL,  -- nome do schema PostgreSQL
    status          VARCHAR(20)  DEFAULT 'active'  CHECK (status IN ('active', 'suspended', 'cancelled', 'trial')),
    created_at      TIMESTAMPTZ  DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  DEFAULT NOW()
);

CREATE INDEX idx_organizations_slug ON organizations(slug);
CREATE INDEX idx_organizations_status ON organizations(status);

-- ============================================
-- PLANOS DE SUBSCRIÇÃO
-- ============================================
CREATE TABLE IF NOT EXISTS plans (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    name                VARCHAR(100) NOT NULL,
    description         TEXT,
    stripe_product_id   VARCHAR(255),
    stripe_price_id_monthly  VARCHAR(255),
    stripe_price_id_yearly   VARCHAR(255),
    price_monthly       DECIMAL(10,2),
    price_yearly        DECIMAL(10,2),
    currency            VARCHAR(3)   DEFAULT 'EUR',
    max_students        INT,                       -- NULL = ilimitado
    max_users           INT,
    features            JSONB        DEFAULT '[]', -- lista de feature keys incluídas
    is_active           BOOLEAN      DEFAULT true,
    sort_order          INT          DEFAULT 0,
    created_at          TIMESTAMPTZ  DEFAULT NOW()
);

-- Dados iniciais dos planos
INSERT INTO plans (name, description, price_monthly, price_yearly, max_students, max_users, features, sort_order)
VALUES
    ('Starter',    'Para pequenas entidades', 29.00,  290.00,  100,  10, '["students","parents","teachers","classgroups","calendar","communication"]', 1),
    ('Pro',        'Para escolas médias',     79.00,  790.00,  500,  50, '["students","parents","teachers","classgroups","calendar","communication","events","payments","documents"]', 2),
    ('Enterprise', 'Sem limites',             199.00, 1990.00, NULL, NULL, '["all"]', 3);

-- ============================================
-- MÓDULOS DA PLATAFORMA
-- ============================================
CREATE TABLE IF NOT EXISTS platform_modules (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    key             VARCHAR(100) UNIQUE NOT NULL,
    name            VARCHAR(255) NOT NULL,
    name_en         VARCHAR(255),
    description     TEXT,
    icon            VARCHAR(100),
    is_core         BOOLEAN      DEFAULT false,    -- módulos core não podem ser desativados
    stripe_price_id VARCHAR(255),
    price_monthly   DECIMAL(10,2),
    sort_order      INT          DEFAULT 0,
    created_at      TIMESTAMPTZ  DEFAULT NOW()
);

-- Módulos iniciais
INSERT INTO platform_modules (key, name, name_en, is_core, sort_order) VALUES
    ('core',            'Core',                    'Core',                  true,  0),
    ('students',        'Alunos',                  'Students',              true,  1),
    ('parents',         'Encarregados de Educação', 'Parents',              true,  2),
    ('teachers',        'Professores',             'Teachers',              true,  3),
    ('classgroups',     'Turmas/Grupos',           'Class Groups',          true,  4),
    ('calendar',        'Calendário',              'Calendar',              false, 5),
    ('communication',   'Comunicação',             'Communication',         false, 6),
    ('events',          'Eventos',                 'Events',                false, 7),
    ('payments',        'Pagamentos',              'Payments',              false, 8),
    ('documents',       'Documentos',              'Documents',             false, 9),
    ('assessments',     'Notas/Avaliações',        'Assessments',           false, 10),
    ('attendance',      'Presenças/Faltas',        'Attendance',            false, 11),
    ('meals',           'Alimentação',             'Meals',                 false, 12),
    ('transport',       'Transporte',              'Transport',             false, 13),
    ('library',         'Biblioteca',              'Library',               false, 14),
    ('hr',              'Recursos Humanos',        'Human Resources',       false, 15);

-- ============================================
-- SUBSCRIÇÕES DAS ORGANIZAÇÕES
-- ============================================
CREATE TABLE IF NOT EXISTS subscriptions (
    id                      UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id         UUID        NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    plan_id                 UUID        NOT NULL REFERENCES plans(id),
    stripe_customer_id      VARCHAR(255),
    stripe_subscription_id  VARCHAR(255) UNIQUE,
    status                  VARCHAR(50)  DEFAULT 'trialing'
        CHECK (status IN ('trialing', 'active', 'past_due', 'cancelled', 'incomplete', 'paused')),
    billing_cycle           VARCHAR(20)  DEFAULT 'monthly' CHECK (billing_cycle IN ('monthly', 'yearly')),
    current_period_start    TIMESTAMPTZ,
    current_period_end      TIMESTAMPTZ,
    trial_end               TIMESTAMPTZ,
    cancel_at_period_end    BOOLEAN      DEFAULT false,
    cancelled_at            TIMESTAMPTZ,
    metadata                JSONB,
    created_at              TIMESTAMPTZ  DEFAULT NOW(),
    updated_at              TIMESTAMPTZ  DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_org ON subscriptions(organization_id);
CREATE INDEX idx_subscriptions_stripe ON subscriptions(stripe_subscription_id);

-- ============================================
-- MÓDULOS ACTIVOS POR ORGANIZAÇÃO
-- ============================================
CREATE TABLE IF NOT EXISTS organization_modules (
    organization_id         UUID        NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    module_key              VARCHAR(100) NOT NULL REFERENCES platform_modules(key),
    is_active               BOOLEAN      DEFAULT true,
    activated_at            TIMESTAMPTZ  DEFAULT NOW(),
    deactivated_at          TIMESTAMPTZ,
    stripe_subscription_item_id VARCHAR(255),
    PRIMARY KEY (organization_id, module_key)
);

-- ============================================
-- AUDIT LOG (GDPR)
-- ============================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id              BIGSERIAL   PRIMARY KEY,
    organization_id UUID        REFERENCES organizations(id),
    user_id         UUID,
    user_email      VARCHAR(255),
    action          VARCHAR(100) NOT NULL,
    resource_type   VARCHAR(100),
    resource_id     TEXT,
    ip_address      INET,
    user_agent      TEXT,
    metadata        JSONB,
    created_at      TIMESTAMPTZ  DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_org ON audit_logs(organization_id);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_created ON audit_logs(created_at);
