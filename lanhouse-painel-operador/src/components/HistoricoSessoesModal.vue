<script setup>
import { ref, watch } from 'vue'
import { apiFetch } from '../api/client'

const props = defineProps({
  usuario: { type: Object, default: null },
})
const emit = defineEmits(['close'])

const sessoes = ref([])
const carregando = ref(true)

function pad(valor) {
  return String(valor).padStart(2, '0')
}

function formatDataHora(valor) {
  const data = new Date(valor)
  return `${pad(data.getDate())}/${pad(data.getMonth() + 1)}/${data.getFullYear()} ${pad(
    data.getHours(),
  )}:${pad(data.getMinutes())}`
}

function formatDuracao(duracaoMinutos) {
  const horas = Math.floor(duracaoMinutos / 60)
  const minutos = duracaoMinutos % 60

  if (horas === 0) {
    return `${minutos}min`
  }

  return `${horas}h ${minutos}min`
}

async function carregarHistorico(usuario) {
  carregando.value = true

  try {
    const dados = await apiFetch(`/api/sessoes/historico/usuario/${usuario.id}`)
    sessoes.value = dados
  } catch (err) {
    if (err.semSessao) {
      emit('close')
      return
    }
  } finally {
    carregando.value = false
  }
}

watch(
  () => props.usuario,
  (usuario) => {
    if (!usuario) return
    carregarHistorico(usuario)
  },
  { immediate: true },
)
</script>

<template>
  <div
    v-if="usuario"
    class="fixed inset-0 z-20 flex items-center justify-center bg-black/70 px-4"
    @click="emit('close')"
  >
    <div
      :class="`w-full max-w-2xl max-h-[80vh] overflow-y-auto border border-purple-deep bg-bg-panel rounded-2xl`"
      @click.stop
    >
      <div class="flex items-start justify-between gap-4 px-6 pb-4 pt-6">
        <div>
          <h2 class="font-display text-xl font-bold text-text-primary">
            Histórico de Sessões
          </h2>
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

      <div class="px-6 pb-6">
        <p v-if="carregando" class="text-text-muted">Carregando histórico...</p>
        <p v-else-if="sessoes.length === 0" class="text-text-muted">
          Nenhuma sessão registrada.
        </p>
        <div v-else class="flex flex-col gap-3">
          <div
            v-for="sessao in sessoes"
            :key="sessao.id"
            class="rounded-xl border border-purple-deep/60 px-4 py-3"
          >
            <div class="flex items-center justify-between gap-3">
              <span class="font-display font-semibold text-text-primary">
                {{ sessao.pcNome }}
              </span>
              <span class="text-sm text-text-muted">
                {{ formatDuracao(sessao.duracaoMinutos) }}
              </span>
            </div>
            <div
              class="mt-2 flex flex-col gap-1 text-sm text-text-muted sm:flex-row sm:items-center sm:gap-2"
            >
              <span>Início: {{ formatDataHora(sessao.inicio) }}</span>
              <span class="hidden sm:inline">·</span>
              <span>
                Fim:
                <template v-if="sessao.fim">{{ formatDataHora(sessao.fim) }}</template>
                <span v-else class="text-purple-glow">Em andamento</span>
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
