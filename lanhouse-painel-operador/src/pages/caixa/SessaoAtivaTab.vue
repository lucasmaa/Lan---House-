<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../../api/client'

const router = useRouter()
const sessoes = ref([])
const carregando = ref(true)
const encerrandoId = ref(null)
const confirmacao = ref('')

function pad(valor) {
  return String(valor).padStart(2, '0')
}

function formatHorarioTermino(sessao) {
  const inicio = new Date(sessao.inicio)
  const fim = new Date(inicio.getTime() + sessao.duracaoMinutos * 60000)
  return `${pad(fim.getHours())}:${pad(fim.getMinutes())}`
}

function idadeBadgeClassName(maiorDeIdade) {
  const classe = maiorDeIdade
    ? 'bg-purple-deep text-text-primary'
    : 'bg-red-900/60 text-text-primary'
  return `inline-block px-2 py-1 font-display text-xs font-semibold tracking-wide ${classe}`
}

onMounted(async () => {
  try {
    const dados = await apiFetch('/api/sessoes/ativas')
    sessoes.value = dados
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
  } finally {
    carregando.value = false
  }
})

watch(confirmacao, (valor, _antigo, onCleanup) => {
  if (!valor) return

  const timeoutId = setTimeout(() => (confirmacao.value = ''), 2000)
  onCleanup(() => clearTimeout(timeoutId))
})

async function handleEncerrar(sessaoId) {
  encerrandoId.value = sessaoId

  try {
    await apiFetch(`/api/sessoes/encerrar/${sessaoId}`, { method: 'POST' })
    sessoes.value = sessoes.value.filter((sessao) => sessao.id !== sessaoId)
    confirmacao.value = 'SessÃ£o encerrada.'
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
  } finally {
    encerrandoId.value = null
  }
}
</script>

<template>
  <p v-if="carregando" class="text-text-muted">Carregando sessÃµes...</p>
  <p v-else-if="sessoes.length === 0" class="text-text-muted">Nenhum PC em uso no momento.</p>
  <div v-else>
    <p v-if="confirmacao" class="mb-4 text-sm text-purple-glow" role="status">
      {{ confirmacao }}
    </p>

    <div class="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
      <div
        v-for="sessao in sessoes"
        :key="sessao.id"
        :class="`border border-purple-deep bg-bg-panel p-6 rounded-xl`"
      >
        <div class="flex items-start justify-between gap-3">
          <h2 class="font-display text-xl font-bold text-text-primary">{{ sessao.pcNome }}</h2>
          <span :class="idadeBadgeClassName(sessao.maiorDeIdade)">
            {{ sessao.maiorDeIdade ? 'MAIOR DE IDADE' : 'MENOR DE IDADE' }}
          </span>
        </div>

        <p class="mt-2 text-text-muted">{{ sessao.usuarioNome }}</p>

        <p class="mt-4 text-sm text-text-muted">
          TÃ©rmino previsto:
          <span class="font-display font-semibold text-text-primary">
            {{ formatHorarioTermino(sessao) }}
          </span>
        </p>

        <button
          type="button"
          :disabled="encerrandoId === sessao.id"
          class="mt-6 w-full rounded-lg border border-red-500 py-2 font-display text-sm font-semibold tracking-wide text-red-400 transition-colors duration-200 hover:bg-red-500/10 disabled:cursor-not-allowed disabled:opacity-60"
          @click="handleEncerrar(sessao.id)"
        >
          {{ encerrandoId === sessao.id ? 'ENCERRANDO...' : 'ENCERRAR SESSÃƒO' }}
        </button>
      </div>
    </div>
  </div>
</template>
