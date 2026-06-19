// src/plugins/i18n.ts
// Configuração de internacionalização PT + EN

import { createI18n } from 'vue-i18n'
import pt from '@/locales/pt.json'
import en from '@/locales/en.json'

export type MessageSchema = typeof pt

export const i18n = createI18n<[MessageSchema], 'pt' | 'en'>({
  legacy: false,            // usar Composition API
  locale: 'pt',
  fallbackLocale: 'en',
  messages: { pt, en },
  datetimeFormats: {
    pt: {
      short: { year: 'numeric', month: '2-digit', day: '2-digit' },
      long: { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' },
      time: { hour: '2-digit', minute: '2-digit' },
    },
    en: {
      short: { year: 'numeric', month: '2-digit', day: '2-digit' },
      long: { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' },
      time: { hour: '2-digit', minute: '2-digit' },
    },
  },
  numberFormats: {
    pt: {
      currency: { style: 'currency', currency: 'EUR', notation: 'standard' },
      decimal: { style: 'decimal', minimumFractionDigits: 2, maximumFractionDigits: 2 },
    },
    en: {
      currency: { style: 'currency', currency: 'EUR', notation: 'standard' },
      decimal: { style: 'decimal', minimumFractionDigits: 2, maximumFractionDigits: 2 },
    },
  },
})
