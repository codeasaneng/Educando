# Educando

> ERP Modular para Educação — Plataforma SaaS multi-tenant

[![CI Backend](https://github.com/codeasaneng/Educando/actions/workflows/ci-backend.yml/badge.svg)](https://github.com/codeasaneng/Educando/actions/workflows/ci-backend.yml)
[![CI Frontend](https://github.com/codeasaneng/Educando/actions/workflows/ci-frontend.yml/badge.svg)](https://github.com/codeasaneng/Educando/actions/workflows/ci-frontend.yml)

## Visão Geral

Plataforma SaaS multi-tenant para qualquer entidade educativa: escolas, creches, academias, clubes desportivos, centros de formação e mais.

**Stack:**
- Backend: Java 21 + Spring Boot 3
- Frontend: Vue 3 + Vite + TypeScript + Vuetify 3
- Auth: Keycloak (self-hosted)
- BD: PostgreSQL (schema-per-tenant)
- Cache: Redis
- Storage: Cloudflare R2
- Pagamentos: Stripe

## Estrutura do Monorepo

```
educando/
├── apps/
│   ├── backend/     # Spring Boot 3 API
│   └── frontend/    # Vue 3 SPA
├── infra/
│   ├── docker/      # Docker Compose local
│   └── scripts/     # Scripts de dev
├── docs/            # Documentação
└── .github/         # CI/CD
```

## Início Rápido

### Pré-requisitos
- Java 21+
- Node 20+
- Docker & Docker Compose

### Setup local

```bash
# 1. Clonar
git clone https://github.com/codeasaneng/Educando.git
cd Educando

# 2. Copiar variáveis de ambiente
cp .env.example .env

# 3. Iniciar infraestrutura local
cd infra/docker
docker compose up -d

# 4. Iniciar backend
cd ../../apps/backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 5. Iniciar frontend (novo terminal)
cd ../frontend
npm install
npm run dev

# 6. Validar tudo antes de commit
../../infra/scripts/validate.sh
```

### URLs locais

| Serviço | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080/api/v1 |
| Keycloak Admin | http://localhost:8180 |
| Maildev | http://localhost:1080 |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |

## Documentação

- [Arquitectura](./docs/architecture/)
- [API Reference](./docs/api/)
- [Módulos](./docs/modules/)

## Licença

Proprietário — © 2025 Educando
