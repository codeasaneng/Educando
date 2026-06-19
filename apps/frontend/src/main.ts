// src/main.ts
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import { router } from './router'
import { vuetify } from './plugins/vuetify'
import { i18n } from './plugins/i18n'
import { initKeycloak } from './plugins/keycloak'
import { useAuthStore } from './stores/auth.store'

async function bootstrap() {
  // 1. Inicializar Keycloak antes de montar a app
  const authenticated = await initKeycloak()

  // 2. Criar app Vue
  const app = createApp(App)
  const pinia = createPinia()

  app
    .use(pinia)
    .use(router)
    .use(vuetify)
    .use(i18n)

  // 3. Se autenticado, carregar dados do utilizador
  if (authenticated) {
    const authStore = useAuthStore()
    await authStore.loadCurrentUser()
  }

  app.mount('#app')
}

bootstrap().catch(console.error)
