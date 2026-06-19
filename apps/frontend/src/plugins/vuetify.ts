// src/plugins/vuetify.ts
// Configuração do Vuetify 3 com tema Educando

import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import { pt } from 'vuetify/locale'
import { en } from 'vuetify/locale'
import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'

/**
 * Tema principal Educando — Azul educativo com acentos vibrantes.
 * Os tokens de cor podem ser sobrescritos por branding de tenant.
 */
const educandoTheme = {
  dark: false,
  colors: {
    // Primária: Azul educativo
    primary: '#2563EB',
    'primary-lighten-1': '#3B82F6',
    'primary-darken-1': '#1D4ED8',

    // Secundária: Violeta/indigo
    secondary: '#7C3AED',
    'secondary-lighten-1': '#8B5CF6',

    // Accent: Âmbar para destaques
    accent: '#F59E0B',

    // Semânticas
    error: '#EF4444',
    warning: '#F97316',
    success: '#10B981',
    info: '#0EA5E9',

    // Backgrounds
    background: '#F8FAFC',
    surface: '#FFFFFF',
    'surface-variant': '#F1F5F9',

    // On colors
    'on-primary': '#FFFFFF',
    'on-secondary': '#FFFFFF',
    'on-background': '#0F172A',
    'on-surface': '#1E293B',
  },
}

const educandoDarkTheme = {
  dark: true,
  colors: {
    primary: '#3B82F6',
    'primary-lighten-1': '#60A5FA',
    'primary-darken-1': '#2563EB',
    secondary: '#8B5CF6',
    accent: '#FBBF24',
    error: '#F87171',
    warning: '#FB923C',
    success: '#34D399',
    info: '#38BDF8',
    background: '#0F172A',
    surface: '#1E293B',
    'surface-variant': '#334155',
    'on-primary': '#FFFFFF',
    'on-secondary': '#FFFFFF',
    'on-background': '#F1F5F9',
    'on-surface': '#E2E8F0',
  },
}

export const vuetify = createVuetify({
  components,
  directives,

  theme: {
    defaultTheme: 'educando',
    themes: {
      educando: educandoTheme,
      educandoDark: educandoDarkTheme,
    },
  },

  locale: {
    locale: 'pt',
    fallback: 'en',
    messages: { pt, en },
  },

  defaults: {
    // Defaults globais para componentes
    VBtn: {
      variant: 'flat',
      rounded: 'lg',
    },
    VTextField: {
      variant: 'outlined',
      density: 'comfortable',
    },
    VSelect: {
      variant: 'outlined',
      density: 'comfortable',
    },
    VCard: {
      rounded: 'lg',
      elevation: 0,
    },
    VDataTable: {
      density: 'comfortable',
    },
  },

  display: {
    mobileBreakpoint: 'sm',
    thresholds: {
      xs: 0,
      sm: 600,
      md: 960,
      lg: 1280,
      xl: 1920,
    },
  },
})
