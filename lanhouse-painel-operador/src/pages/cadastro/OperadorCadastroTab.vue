<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../../api/client'

// { email, senha } do gerente que autorizou na tela anterior; vão no corpo do POST
// para o back-end conferir de novo (ele recusa o cadastro se não baterem).
const props = defineProps({
  credenciaisGerente: { type: Object, required: true },
})

const router = useRouter()
const nome = ref('')
const email = ref('')
const senha = ref('')
const confirmarSenha = ref('')
const perfil = ref('CAIXA')
const enviando = ref(false)
const mensagemSucesso = ref('')
const erro = ref('')

const campoClassName =
  'flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]'
const inputClassName =
  'w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none'

watch(mensagemSucesso, (mensagem, _antiga, onCleanup) => {
  if (!mensagem) return

  const timeoutId = setTimeout(() => (mensagemSucesso.value = ''), 3000)
  onCleanup(() => clearTimeout(timeoutId))
})

async function handleSubmit() {
  erro.value = ''

  if (senha.value !== confirmarSenha.value) {
    erro.value = 'As senhas não conferem.'
    return
  }

  enviando.value = true

  try {
    await apiFetch('/api/operadores', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nome: nome.value,
        email: email.value,
        senha: senha.value,
        perfil: perfil.value,
        gerenteEmail: props.credenciaisGerente.email,
        gerenteSenha: props.credenciaisGerente.senha,
      }),
    })
    mensagemSucesso.value = 'Operador cadastrado com sucesso.'
    nome.value = ''
    email.value = ''
    senha.value = ''
    confirmarSenha.value = ''
    perfil.value = 'CAIXA'
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
    erro.value = err.message
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <form class="flex max-w-md flex-col gap-6" @submit.prevent="handleSubmit">
    <div>
      <label for="operadorNome" class="mb-1 block text-sm text-text-muted">Nome</label>
      <div :class="campoClassName">
        <input id="operadorNome" v-model="nome" type="text" required placeholder="Nome completo" :class="inputClassName" />
      </div>
    </div>

    <div>
      <label for="operadorEmail" class="mb-1 block text-sm text-text-muted">E-mail</label>
      <div :class="campoClassName">
        <input
          id="operadorEmail"
          v-model="email"
          type="email"
          required
          placeholder="email@lanhouse.com"
          :class="inputClassName"
        />
      </div>
    </div>

    <div>
      <label for="operadorSenha" class="mb-1 block text-sm text-text-muted">Senha</label>
      <div :class="campoClassName">
        <input
          id="operadorSenha"
          v-model="senha"
          type="password"
          autocomplete="new-password"
          required
          placeholder="Senha de acesso"
          :class="inputClassName"
        />
      </div>
    </div>

    <div>
      <label for="operadorConfirmarSenha" class="mb-1 block text-sm text-text-muted">Confirmar senha</label>
      <div :class="campoClassName">
        <input
          id="operadorConfirmarSenha"
          v-model="confirmarSenha"
          type="password"
          autocomplete="new-password"
          required
          placeholder="Repita a senha"
          :class="inputClassName"
        />
      </div>
    </div>

    <div>
      <label for="operadorPerfil" class="mb-1 block text-sm text-text-muted">Perfil</label>
      <div :class="campoClassName">
        <select id="operadorPerfil" v-model="perfil" :class="`${inputClassName} cursor-pointer`">
          <option value="GERENTE" class="bg-bg-panel">Gerente</option>
          <option value="CAIXA" class="bg-bg-panel">Caixa</option>
        </select>
      </div>
    </div>

    <button
      type="submit"
      :disabled="enviando"
      :class="`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 rounded-lg`"
    >
      {{ enviando ? 'CADASTRANDO...' : 'CADASTRAR OPERADOR' }}
    </button>

    <p v-if="mensagemSucesso" class="text-sm text-purple-glow" role="status">
      {{ mensagemSucesso }}
    </p>

    <p v-if="erro" class="text-sm text-red-400" role="alert">
      {{ erro }}
    </p>
  </form>
</template>
