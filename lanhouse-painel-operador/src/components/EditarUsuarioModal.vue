<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../api/client'

const props = defineProps({
  usuario: { type: Object, default: null },
})
// 'salvo' devolve o usuário atualizado pelo back-end, para a lista trocar só ele.
const emit = defineEmits(['close', 'salvo'])

const router = useRouter()
const nome = ref('')
const email = ref('')
const tipoUsuario = ref('NORMAL')
const enviando = ref(false)
const erro = ref('')

const campoClassName =
  'flex items-center rounded-lg border border-purple-deep bg-bg-void px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]'
const inputClassName =
  'w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none'

// Cada vez que o modal abre com um usuário, preenche o formulário com os dados atuais.
watch(
  () => props.usuario,
  (usuario) => {
    if (!usuario) return
    nome.value = usuario.nome
    email.value = usuario.email
    tipoUsuario.value = usuario.tipoUsuario ?? 'NORMAL'
    erro.value = ''
  },
  { immediate: true },
)

async function handleSubmit() {
  erro.value = ''
  enviando.value = true

  try {
    const atualizado = await apiFetch(`/api/usuarios/${props.usuario.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nome: nome.value,
        email: email.value,
        tipoUsuario: tipoUsuario.value,
      }),
    })
    emit('salvo', atualizado)
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
    // Fica aberto para a pessoa corrigir (ex.: e-mail já usado por outro usuário).
    erro.value = err.message
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <div
    v-if="usuario"
    class="fixed inset-0 z-20 flex items-center justify-center bg-black/70 px-4"
    @click="emit('close')"
  >
    <div
      :class="`w-full max-w-md max-h-[80vh] overflow-y-auto border border-purple-deep bg-bg-panel rounded-2xl`"
      @click.stop
    >
      <div class="flex items-start justify-between gap-4 px-6 pb-4 pt-6">
        <div>
          <h2 class="font-display text-xl font-bold text-text-primary">Editar Usuário</h2>
          <p class="mt-1 text-text-muted">{{ usuario.nome }}</p>
        </div>
        <button
          type="button"
          aria-label="Fechar"
          class="text-text-muted transition-colors duration-200 hover:text-text-primary"
          @click="emit('close')"
        >
          <svg
            class="h-5 w-5"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.75"
            aria-hidden="true"
          >
            <path d="M6 6l12 12M18 6 6 18" />
          </svg>
        </button>
      </div>

      <form class="flex flex-col gap-6 px-6 pb-6" @submit.prevent="handleSubmit">
        <div>
          <label for="editarNome" class="mb-1 block text-sm text-text-muted">Nome</label>
          <div :class="campoClassName">
            <input id="editarNome" v-model="nome" type="text" required :class="inputClassName" />
          </div>
        </div>

        <div>
          <label for="editarEmail" class="mb-1 block text-sm text-text-muted">E-mail</label>
          <div :class="campoClassName">
            <input id="editarEmail" v-model="email" type="email" required :class="inputClassName" />
          </div>
        </div>

        <div>
          <label for="editarTipo" class="mb-1 block text-sm text-text-muted">Tipo</label>
          <div :class="campoClassName">
            <select id="editarTipo" v-model="tipoUsuario" :class="`${inputClassName} cursor-pointer`">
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
          {{ enviando ? 'SALVANDO...' : 'SALVAR' }}
        </button>

        <p v-if="erro" class="text-sm text-red-400" role="alert">
          {{ erro }}
        </p>
      </form>
    </div>
  </div>
</template>
