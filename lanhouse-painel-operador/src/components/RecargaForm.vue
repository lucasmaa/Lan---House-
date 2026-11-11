<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../api/client'

// Formulário de recarga compartilhado.
// - Sem props (aba Recarga do Caixa): a pessoa digita o ID do usuário.
// - Com usuarioId/usuarioNome (modal do mapa de PCs): o ID já vem pronto e só o nome aparece.
const props = defineProps({
  usuarioId: { type: Number, default: null },
  usuarioNome: { type: String, default: '' },
})
// 'sucesso' avisa quem usa o formulário (ex.: o modal, para fechar sozinho).
const emit = defineEmits(['sucesso'])

const router = useRouter()
const nomeOperador = ref('')
const carregandoOperador = ref(true)
// Campos numéricos guardados como texto (igual ao input controlado do React);
// a conversão para número acontece só no envio.
const usuarioIdDigitado = ref('')
const valor = ref('')
const enviando = ref(false)
const mensagemSucesso = ref('')
const erro = ref('')

const usuarioFixo = computed(() => props.usuarioId != null)

const campoClassName =
  'flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]'
const inputClassName =
  'w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none'

onMounted(async () => {
  try {
    const dados = await apiFetch('/api/auth/me')
    nomeOperador.value = dados.nome
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
  } finally {
    carregandoOperador.value = false
  }
})

watch(mensagemSucesso, (mensagem, _antiga, onCleanup) => {
  if (!mensagem) return

  const timeoutId = setTimeout(() => (mensagemSucesso.value = ''), 3000)
  onCleanup(() => clearTimeout(timeoutId))
})

async function handleSubmit() {
  erro.value = ''
  enviando.value = true

  try {
    await apiFetch('/api/recargas', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        usuarioId: usuarioFixo.value ? props.usuarioId : Number(usuarioIdDigitado.value),
        valor: Number(valor.value),
        operador: nomeOperador.value,
      }),
    })
    mensagemSucesso.value = 'Saldo adicionado com sucesso.'
    usuarioIdDigitado.value = ''
    valor.value = ''
    emit('sucesso')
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
    <p v-if="usuarioFixo" class="text-sm text-text-muted">
      Adicionando saldo para:
      <span class="font-display font-semibold text-text-primary">{{ usuarioNome }}</span>
    </p>

    <div v-else>
      <label for="recargaUsuarioId" class="mb-1 block text-sm text-text-muted">ID do Usuário</label>
      <div :class="campoClassName">
        <input
          id="recargaUsuarioId"
          name="usuarioId"
          type="number"
          required
          placeholder="ID do usuário"
          :value="usuarioIdDigitado"
          :class="inputClassName"
          @input="usuarioIdDigitado = $event.target.value"
        />
      </div>
    </div>

    <div>
      <label for="recargaValor" class="mb-1 block text-sm text-text-muted">Valor (R$)</label>
      <div :class="campoClassName">
        <input
          id="recargaValor"
          name="valor"
          type="number"
          step="0.01"
          min="0.01"
          required
          placeholder="0,00"
          :value="valor"
          :class="inputClassName"
          @input="valor = $event.target.value"
        />
      </div>
    </div>

    <button
      type="submit"
      :disabled="enviando || carregandoOperador"
      class="mt-2 w-full rounded-lg bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60"
    >
      {{ enviando ? 'ADICIONANDO...' : 'ADICIONAR SALDO' }}
    </button>

    <p v-if="mensagemSucesso" class="text-sm text-purple-glow" role="status">
      {{ mensagemSucesso }}
    </p>

    <p v-if="erro" class="text-sm text-red-400" role="alert">
      {{ erro }}
    </p>
  </form>
</template>
