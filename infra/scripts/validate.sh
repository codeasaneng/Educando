#!/usr/bin/env bash
# ==============================================
# validate.sh — Valida TUDO antes de um commit
# Corre lint + typecheck + testes + build
# ==============================================
set -e

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BACKEND="$ROOT/apps/backend"
FRONTEND="$ROOT/apps/frontend"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log() { echo -e "${YELLOW}▶ $1${NC}"; }
ok()  { echo -e "${GREEN}✅ $1${NC}"; }
err() { echo -e "${RED}❌ $1${NC}"; exit 1; }

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║      Educando — Validação Completa       ║"
echo "╚══════════════════════════════════════════╝"
echo ""

# ---- BACKEND ----
log "Backend: Checkstyle (lint)"
cd "$BACKEND"
./mvnw checkstyle:check -q || err "Backend lint falhou"
ok "Backend lint OK"

log "Backend: Testes unitários"
./mvnw test -q || err "Backend testes falharam"
ok "Backend testes OK"

log "Backend: Build"
./mvnw package -DskipTests -q || err "Backend build falhou"
ok "Backend build OK"

# ---- FRONTEND ----
log "Frontend: Lint (ESLint)"
cd "$FRONTEND"
npm run lint || err "Frontend lint falhou"
ok "Frontend lint OK"

log "Frontend: TypeCheck"
npm run typecheck || err "Frontend typecheck falhou"
ok "Frontend typecheck OK"

log "Frontend: Testes unitários (Vitest)"
npm run test:unit -- --run || err "Frontend testes falharam"
ok "Frontend testes OK"

log "Frontend: Build"
npm run build || err "Frontend build falhou"
ok "Frontend build OK"

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║  ✅ Tudo validado — seguro para commit!  ║"
echo "╚══════════════════════════════════════════╝"
echo ""
