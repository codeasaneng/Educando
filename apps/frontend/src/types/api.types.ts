// src/types/api.types.ts
// Tipos genéricos para respostas da API

/**
 * Resposta paginada da API (compatível com Spring Page)
 */
export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number        // página actual (0-indexed)
  size: number
  first: boolean
  last: boolean
  empty: boolean
}

/**
 * Parâmetros de paginação para requests
 */
export interface PaginationParams {
  page?: number
  size?: number
  sort?: string
  search?: string
}

/**
 * Problem Detail RFC 7807 — formato de erro da API
 */
export interface ApiError {
  type?: string
  title: string
  status: number
  detail: string
  instance?: string
  timestamp?: string
  fieldErrors?: Record<string, string>
  code?: string
}

/**
 * Resultado de uma operação assíncrona
 */
export type AsyncResult<T> =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'success'; data: T }
  | { status: 'error'; error: ApiError }
