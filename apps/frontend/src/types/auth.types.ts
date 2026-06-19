// src/types/auth.types.ts

export type UserRole =
  | 'SUPER_ADMIN'
  | 'ORG_ADMIN'
  | 'STAFF'
  | 'TEACHER'
  | 'PARENT'
  | 'STUDENT'

export interface CurrentUser {
  id: string
  email: string
  firstName: string
  lastName: string
  roles: UserRole[]
  organizationSlug?: string
  avatarUrl?: string
}

export interface AuthState {
  user: CurrentUser | null
  isAuthenticated: boolean
  isLoading: boolean
}
