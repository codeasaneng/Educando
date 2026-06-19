// src/types/organization.types.ts

export type OrganizationStatus = 'TRIAL' | 'ACTIVE' | 'SUSPENDED' | 'CANCELLED'

export type OrganizationType =
  | 'SCHOOL'
  | 'KINDERGARTEN'
  | 'COLLEGE'
  | 'STUDY_CENTER'
  | 'ACADEMY'
  | 'MUSIC_SCHOOL'
  | 'DANCE_SCHOOL'
  | 'SWIM_SCHOOL'
  | 'SPORTS_CLUB'
  | 'TRAINING_CENTER'
  | 'OTHER'

export interface OrganizationBranding {
  primaryColor?: string
  logo?: string
  favicon?: string
  font?: string
}

export interface OrganizationSettings {
  academicYearStart?: string   // "09-01" (mês-dia)
  academicYearEnd?: string     // "07-31"
  currency?: string            // "EUR"
  timezone?: string
}

export interface Organization {
  id: string
  slug: string
  name: string
  type: OrganizationType
  email: string
  phone?: string
  country: string
  timezone: string
  locale: string
  address?: Record<string, unknown>
  branding?: OrganizationBranding
  settings?: OrganizationSettings
  status: OrganizationStatus
  createdAt: string
  updatedAt: string
}

export interface CreateOrganizationRequest {
  name: string
  type: OrganizationType
  email: string
  phone?: string
  country?: string
  timezone?: string
  locale?: string
  address?: Record<string, unknown>
  branding?: OrganizationBranding
  settings?: OrganizationSettings
}
