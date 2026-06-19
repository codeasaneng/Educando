-- =============================================
-- PostgreSQL init: criar schemas necessários
-- Este script corre uma só vez no arranque
-- =============================================

-- Schema para o Keycloak
CREATE SCHEMA IF NOT EXISTS keycloak;

-- Schema para a plataforma (tabelas globais)
-- As tabelas são criadas pelo Flyway (backend)
-- Este ficheiro apenas garante que os schemas existem

GRANT ALL PRIVILEGES ON SCHEMA keycloak TO educando;
GRANT ALL PRIVILEGES ON DATABASE educando TO educando;
