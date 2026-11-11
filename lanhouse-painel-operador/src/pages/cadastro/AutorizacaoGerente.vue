<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../../api/client'

// Pede e-mail + senha de um GERENTE antes de liberar uma ação restrita.
// Só confere as credenciais: a sessão de quem está logado não muda.
const emit = defineEmits(['autorizado'])

const router = useRouter()
const email = ref('')
const senha = ref('')
const enviando = ref(false)
const erro = ref('')

const campoClassName =
  'flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]'
const inputClassName =
  'w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none'

async function handleSubmit() {
  erro.value = ''
  enviando.value = true

  try {
    await apiFetch('/api/auth/autorizar-gerente', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, senha: senha.value }),
    })
    // Repassa as credenciais: o POST /api/operadores confere de novo no back-end.
    emit('autorizado', { email: email.value, senha: senha.value })
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
    erro.value = 'Credenciais de gerente inválidas'
    senha.value = ''
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <form class="flex max-w-md flex-col gap-6" @submit.prevent="handleSubmit">
    <p class="text-sm text-text-muted">
      O cadastro de operadores precisa da autorização de um gerente.
    </p>

    <div>
      <label for="gerenteEmail" class="mb-1 block text-sm text-text-muted">E-mail do gerente</label>
      <div :class="campoClassName">
        <input
          id="gerenteEmail"
          v-model="email"
          type="email"
          autocomplete="off"
          required
          placeholder="gerente@lanhouse.com"
          :class="inputClassName"
        />
      </div>
    </div>

    <div>
      <label for="gerenteSenha" class="mb-1 block text-sm text-text-muted">Senha do gerente</label>
      <div :class="campoClassName">
        <input
          id="gerenteSenha"
          v-model="senha"
          type="password"
          autocomplete="off"
          required
          placeholder="Senha"
          :class="inputClassName"
        />
      </div>
    </div>

    <button
      type="submit"
      :disabled="enviando"
      :class="`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 rounded-lg`"
    >
      {{ enviando ? 'CONFERINDO...' : 'CONFIRMAR' }}
    </button>

    <p v-if="erro" class="text-sm text-red-400" role="alert">
      {{ erro }}
    </p>
  </form>
</template>
