// src/services/api.client.ts
// Axios instance com interceptors para auth e tenancy

import axios, { type AxiosInstance, type AxiosResponse } from 'axios'
import { getToken } from '@/plugins/keycloak'
import type { ApiError } from '@/types/api.types'

/**
 * Instância Axios configurada para a API Educando.
 *
 * Features:
 * - Injecta Bearer token do Keycloak em cada request
 * - Injecta X-Tenant-Slug quando disponível
 * - Transforma erros RFC 7807 em ApiError tipado
 * - Timeout de 30 segundos
 */
const apiClient: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_URL as string,
  timeout: 30_000,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  },
})

// Request interceptor — adicionar auth e tenant
apiClient.interceptors.request.use(
  (config) => {
    // Token JWT do Keycloak
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // Tenant slug da URL actual (path-based routing)
    const orgSlug = extractOrgSlugFromUrl()
    if (orgSlug) {
      config.headers['X-Tenant-Slug'] = orgSlug
    }

    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor — normalizar erros
apiClient.interceptors.response.use(
  (response: AxiosResponse) => response,
  (error) => {
    if (error.response) {
      const apiError: ApiError = {
        title: error.response.data?.title || 'Erro',
        status: error.response.status,
        detail: error.response.data?.detail || error.message,
        instance: error.response.data?.instance,
        fieldErrors: error.response.data?.fieldErrors,
        code: error.response.data?.code,
      }
      return Promise.reject(apiError)
    }

    if (error.request) {
      const networkError: ApiError = {
        title: 'Erro de rede',
        status: 0,
        detail: 'Sem ligação ao servidor. Verifica a tua ligação à internet.',
      }
      return Promise.reject(networkError)
    }

    return Promise.reject(error)
  }
)

/**
 * Extrai o slug da organização da URL actual.
 * Ex: /org/escola-abc/students → "escola-abc"
 */
function extractOrgSlugFromUrl(): string | null {
  const match = window.location.pathname.match(/\/org\/([^/]+)/)
  return match ? match[1] : null
}

export default apiClient
