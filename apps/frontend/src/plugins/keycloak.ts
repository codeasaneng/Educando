// src/plugins/keycloak.ts
// Integração Keycloak para autenticação

import Keycloak from 'keycloak-js'

const keycloakConfig = {
  url: import.meta.env.VITE_KEYCLOAK_URL as string,
  realm: import.meta.env.VITE_KEYCLOAK_REALM as string,
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID as string,
}

/**
 * Instância singleton do Keycloak.
 * Inicializada em main.ts antes de montar a app.
 */
export const keycloak = new Keycloak(keycloakConfig)

/**
 * Inicializa o Keycloak com PKCE e check-sso silencioso.
 *
 * @returns true se autenticado, false caso contrário
 */
export async function initKeycloak(): Promise<boolean> {
  try {
    const authenticated = await keycloak.init({
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
    })

    if (authenticated) {
      // Actualizar token automaticamente quando expira
      setupTokenRefresh()
    }

    return authenticated
  } catch (error) {
    console.error('Keycloak initialization failed:', error)
    return false
  }
}

/**
 * Renova o token automaticamente a cada 30 segundos
 * se estiver prestes a expirar.
 */
function setupTokenRefresh(): void {
  setInterval(async () => {
    try {
      await keycloak.updateToken(60) // renova se expira em < 60s
    } catch {
      console.warn('Token refresh failed — a redirecionar para login')
      keycloak.login()
    }
  }, 30_000)
}

/**
 * Obtém o token de acesso actual para chamadas à API.
 */
export function getToken(): string | undefined {
  return keycloak.token
}

/**
 * Verifica se o utilizador tem um role específico.
 */
export function hasRole(role: string): boolean {
  return keycloak.hasRealmRole(role)
}
