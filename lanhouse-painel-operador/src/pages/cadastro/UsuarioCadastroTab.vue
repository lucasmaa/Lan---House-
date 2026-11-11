<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../../api/client'

const router = useRouter()
const nome = ref('')
const email = ref('')
const pin = ref('')
const dataNascimento = ref('')
const tipoUsuario = ref('NORMAL')
const enviando = ref(false)
const mensagemSucesso = ref('')
const erro = ref('')

// Data de nascimento precisa estar no passado (@Past no back-end).
const hoje = new Date().toISOString().slice(0, 10)

const campoClassName =
  'flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]'
const inputClassName =
  'w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none'

// Aceita só dígitos. Também corrige o valor do próprio input, porque se o ref
// não mudar (ex.: "123" -> "123a" -> "123") o Vue não re-renderiza o campo.
function filtrarPin(event) {
  const somenteDigitos = event.target.value.replace(/\D/g, '').slice(0, 4)
  event.target.value = somenteDigitos
  pin.value = somenteDigitos
}

watch(mensagemSucesso, (mensagem, _antiga, onCleanup) => {
  if (!mensagem) return

  const timeoutId = setTimeout(() => (mensagemSucesso.value = ''), 3000)
  onCleanup(() => clearTimeout(timeoutId))
})

async function handleSubmit() {
  erro.value = ''
  enviando.value = true

  try {
    await apiFetch('/api/usuarios', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nome: nome.value,
        email: email.value,
        pin: pin.value,
        dataNascimento: dataNascimento.value,
        tipoUsuario: tipoUsuario.value,
      }),
    })
    mensagemSucesso.value = 'Usuário cadastrado com sucesso.'
    nome.value = ''
    email.value = ''
    pin.value = ''
    dataNascimento.value = ''
    tipoUsuario.value = 'NORMAL'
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
      <label for="usuarioNome" class="mb-1 block text-sm text-text-muted">Nome</label>
      <div :class="campoClassName">
        <input id="usuarioNome" v-model="nome" type="text" required placeholder="Nome completo" :class="inputClassName" />
      </div>
    </div>

    <div>
      <label for="usuarioEmail" class="mb-1 block text-sm text-text-muted">E-mail</label>
      <div :class="campoClassName">
        <input
          id="usuarioEmail"
          v-model="email"
          type="email"
          required
          placeholder="email@exemplo.com"
          :class="inputClassName"
        />
      </div>
    </div>

    <div>
      <label for="usuarioPin" class="mb-1 block text-sm text-text-muted">PIN (4 dígitos)</label>
      <div :class="campoClassName">
        <input
          id="usuarioPin"
          :value="pin"
          type="password"
          inputmode="numeric"
          autocomplete="new-password"
          required
          minlength="4"
          maxlength="4"
          pattern="\d{4}"
          title="O PIN deve ter exatamente 4 dígitos numéricos"
          placeholder="••••"
          :class="inputClassName"
          @input="filtrarPin"
        />
      </div>
    </div>

    <div>
      <label for="usuarioNascimento" class="mb-1 block text-sm text-text-muted">Data de Nascimento</label>
      <div :class="campoClassName">
        <input
          id="usuarioNascimento"
          v-model="dataNascimento"
          type="date"
          required
          :max="hoje"
          :class="`${inputClassName} [color-scheme:dark]`"
        />
      </div>
    </div>

    <div>
      <label for="usuarioTipo" class="mb-1 block text-sm text-text-muted">Tipo</label>
      <div :class="campoClassName">
        <select id="usuarioTipo" v-model="tipoUsuario" :class="`${inputClassName} cursor-pointer`">
          <option value="NORMAL" class="bg-bg-panel">Normal</option>
          <option value="VIP" class="bg-bg-panel">VIP</option>
        </select>
      </div>
    </div>

    <button
      type="submit"
      :disabled="enviando"
      :class="`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 rounded-lg`"
    >
      {{ enviando ? 'CADASTRANDO...' : 'CADASTRAR USUÁRIO' }}
    </button>

    <p v-if="mensagemSucesso" class="text-sm text-purple-glow" role="status">
      {{ mensagemSucesso }}
    </p>

    <p v-if="erro" class="text-sm text-red-400" role="alert">
      {{ erro }}
    </p>
  </form>
</template>
