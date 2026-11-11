<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../api/client'

const router = useRouter()
const email = ref('')
const senha = ref('')
const erro = ref('')
const carregando = ref(false)

async function handleSubmit() {
  erro.value = ''
  carregando.value = true

  try {
    await apiFetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, senha: senha.value }),
    })
    router.push('/painel/usuarios')
  } catch (err) {
    erro.value = err.message
  } finally {
    carregando.value = false
  }
}
</script>

<template>
  <div class="flex min-h-screen items-center justify-center bg-bg-void px-4 py-10 font-body">
    <div class="flex w-full max-w-md flex-col gap-6">
      <div class="flex justify-center">
        <img src="/qgx1-logo.png" alt="QGX1" class="w-full max-w-[60%]" />
      </div>

      <div class="w-full rounded-xl bg-bg-panel px-8 py-12 sm:px-12">
        <h1 class="font-display text-3xl font-bold text-text-primary">
          PAINEL DO OPERADOR
        </h1>
        <p class="mt-2 font-body text-text-muted">
          Acesse sua conta para gerenciar a lan house.
        </p>

        <form class="mt-10 flex flex-col gap-6" @submit.prevent="handleSubmit">
          <div>
            <label for="email" class="sr-only">E-mail</label>
            <div
              class="flex items-center gap-3 rounded-lg border border-purple-deep bg-bg-void px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
            >
              <svg
                class="h-5 w-5 text-text-muted"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="1.75"
                aria-hidden="true"
              >
                <rect x="3" y="5" width="18" height="14" rx="2" />
                <path d="m3 7 9 6 9-6" />
              </svg>
              <input
                id="email"
                v-model="email"
                name="email"
                type="email"
                autocomplete="email"
                placeholder="Seu e-mail"
                class="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label for="senha" class="sr-only">Senha</label>
            <div
              class="flex items-center gap-3 rounded-lg border border-purple-deep bg-bg-void px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
            >
              <svg
                class="h-5 w-5 text-text-muted"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="1.75"
                aria-hidden="true"
              >
                <rect x="4" y="11" width="16" height="9" rx="2" />
                <path d="M8 11V7a4 4 0 0 1 8 0v4" />
              </svg>
              <input
                id="senha"
                v-model="senha"
                name="senha"
                type="password"
                autocomplete="current-password"
                placeholder="Senha"
                class="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
              />
            </div>
          </div>

          <button
            type="submit"
            :disabled="carregando"
            :class="`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 rounded-lg`"
          >
            {{ carregando ? 'ENTRANDO...' : 'ENTRAR' }}
          </button>

          <p v-if="erro" class="text-sm text-red-400" role="alert">
            {{ erro }}
          </p>
        </form>
      </div>
    </div>
  </div>
</template>
