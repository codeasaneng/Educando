#!/usr/bin/env bash
# ==============================================
# setup-dev.sh — Setup inicial do ambiente local
# Corre uma vez após clonar o repo
# ==============================================
set -e

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

log()  { echo -e "${YELLOW}▶ $1${NC}"; }
ok()   { echo -e "${GREEN}✅ $1${NC}"; }
info() { echo -e "${BLUE}ℹ $1${NC}"; }
err()  { echo -e "${RED}❌ $1${NC}"; exit 1; }

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║     Educando — Setup Ambiente Local      ║"
echo "╚══════════════════════════════════════════╝"
echo ""

# Verificar pré-requisitos
log "A verificar pré-requisitos..."

command -v java >/dev/null 2>&1 || err "Java 21+ não encontrado. Instala: https://adoptium.net"
command -v node >/dev/null 2>&1 || err "Node 20+ não encontrado. Instala: https://nodejs.org"
command -v docker >/dev/null 2>&1 || err "Docker não encontrado. Instala: https://docs.docker.com/get-docker"
command -v docker >/dev/null 2>&1 && docker compose version >/dev/null 2>&1 || err "Docker Compose não encontrado."

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
[ "$JAVA_VERSION" -ge 21 ] || err "Java 21+ necessário. Versão encontrada: $JAVA_VERSION"
ok "Pré-requisitos OK"

# Copiar .env se não existir
if [ ! -f "$ROOT/.env" ]; then
  log "A criar .env a partir de .env.example..."
  cp "$ROOT/.env.example" "$ROOT/.env"
  ok ".env criado — edita os valores antes de arrancar!"
else
  info ".env já existe, a saltar."
fi

# Dar permissões aos scripts
chmod +x "$ROOT/infra/scripts/"*.sh
ok "Permissões dos scripts OK"

# Instalar dependências do frontend
log "A instalar dependências do frontend..."
cd "$ROOT/apps/frontend"
npm install
ok "Frontend: dependências instaladas"

# Iniciar Docker
log "A iniciar infraestrutura Docker..."
cd "$ROOT/infra/docker"
docker compose up -d
ok "Docker Compose a correr"

# Esperar pelo PostgreSQL
log "A aguardar PostgreSQL ficar pronto..."
until docker exec educando-postgres pg_isready -U educando >/dev/null 2>&1; do
  sleep 1
done
ok "PostgreSQL pronto"

# Aguardar Keycloak
log "A aguardar Keycloak ficar pronto (pode demorar ~30s)..."
until curl -sf "http://localhost:8180/auth/realms/educando" >/dev/null 2>&1; do
  sleep 3
done
ok "Keycloak pronto"

echo ""
echo "╔══════════════════════════════════════════════════════════╗"
echo "║  ✅ Setup completo!                                      ║"
echo "║                                                          ║"
echo "║  Próximos passos:                                        ║"
echo "║  1. Edita o .env com as tuas chaves Stripe e R2         ║"
echo "║  2. cd apps/backend && ./mvnw spring-boot:run           ║"
echo "║  3. cd apps/frontend && npm run dev                     ║"
echo "║                                                          ║"
echo "║  URLs:                                                   ║"
echo "║  Frontend:  http://localhost:5173                       ║"
echo "║  Backend:   http://localhost:8080/api/v1                ║"
echo "║  Keycloak:  http://localhost:8180 (admin/admin)         ║"
echo "║  Maildev:   http://localhost:1080                       ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""
