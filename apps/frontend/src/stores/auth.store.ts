// src/stores/auth.store.ts
import { defineStore } from 'pinia'
import { keycloak, hasRole } from '@/plugins/keycloak'
import type { CurrentUser, UserRole } from '@/types/auth.types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as CurrentUser | null,
    isAuthenticated: false,
    isLoading: false,
  }),

  getters: {
    fullName: (state) =>
      state.user ? `${state.user.firstName} ${state.user.lastName}` : '',

    isSuperAdmin: (state) =>
      state.user?.roles.includes('SUPER_ADMIN') ?? false,

    isOrgAdmin: (state) =>
      state.user?.roles.includes('ORG_ADMIN') ?? false,

    isStaff: (state) =>
      state.user?.roles.includes('STAFF') ?? false,

    isTeacher: (state) =>
      state.user?.roles.includes('TEACHER') ?? false,

    isParent: (state) =>
      state.user?.roles.includes('PARENT') ?? false,

    hasAdminAccess: (state) =>
      (state.user?.roles ?? []).some((r) =>
        (['SUPER_ADMIN', 'ORG_ADMIN', 'STAFF'] as UserRole[]).includes(r)
      ),
  },

  actions: {
    /**
     * Carrega o utilizador actual a partir do token Keycloak.
     */
    async loadCurrentUser() {
      if (!keycloak.authenticated || !keycloak.tokenParsed) return

      const token = keycloak.tokenParsed
      const realmRoles = (token['realm_access'] as { roles: string[] })?.roles ?? []

      this.user = {
        id: token['sub'] as string,
        email: token['email'] as string,
        firstName: token['given_name'] as string ?? '',
        lastName: token['family_name'] as string ?? '',
        roles: realmRoles as UserRole[],
        organizationSlug: token['organization_slug'] as string | undefined,
        avatarUrl: token['picture'] as string | undefined,
      }

      this.isAuthenticated = true
    },

    /**
     * Verifica se o utilizador tem um role específico.
     */
    checkRole(role: UserRole): boolean {
      return hasRole(role)
    },

    /**
     * Redireciona para a página de login do Keycloak.
     */
    login() {
      keycloak.login({
        redirectUri: window.location.href,
      })
    },

    /**
     * Faz logout e redireciona para a landing page.
     */
    logout() {
      this.user = null
      this.isAuthenticated = false
      keycloak.logout({
        redirectUri: window.location.origin,
      })
    },
  },
})
