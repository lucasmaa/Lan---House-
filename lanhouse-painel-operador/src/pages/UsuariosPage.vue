<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../api/client'
import { usePcsAoVivo } from '../api/statusPcs'
import AdicionarSaldoModal from '../components/AdicionarSaldoModal.vue'

// Releitura de segurança das sessões (ex.: pacote comprado estende a duração
// sem mudar o status do PC). Mudanças de status já disparam releitura na hora.
const RELEITURA_SESSOES_MS = 60000
const ORDEM_CATEGORIAS = ['MESTRE', 'DIAMANTE']

const router = useRouter()
const { pcs } = usePcsAoVivo()
const sessoes = ref([])
const carregandoSessoes = ref(true)
const agora = ref(Date.now())
// Sessão do PC clicado no mapa (abre o modal de adicionar saldo) ou null.
const sessaoAdicionarSaldo = ref(null)

let relogioId = null
let releituraId = null

async function carregarSessoes() {
  try {
    sessoes.value = await apiFetch('/api/sessoes/ativas')
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
  } finally {
    carregandoSessoes.value = false
  }
}

onMounted(() => {
  carregarSessoes()
  relogioId = setInterval(() => (agora.value = Date.now()), 1000)
  releituraId = setInterval(carregarSessoes, RELEITURA_SESSOES_MS)
})

onUnmounted(() => {
  clearInterval(relogioId)
  clearInterval(releituraId)
})

// Quando algum PC entra ou sai de uso, a lista de sessões ativas mudou: busca de novo.
const pcsEmUso = computed(() =>
  (pcs.value ?? [])
    .filter((pc) => pc.status === 'EM_USO')
    .map((pc) => pc.nome)
    .sort()
    .join('|'),
)
watch(pcsEmUso, (atual, anterior) => {
  if (anterior !== undefined) carregarSessoes()
})

const sessaoPorPc = computed(() => new Map(sessoes.value.map((s) => [s.pcNome, s])))
const categoriaPorPc = computed(() => new Map((pcs.value ?? []).map((pc) => [pc.nome, pc.categoria])))

// Uma fileira por categoria (MESTRE em cima, DIAMANTE embaixo), ordenada por nome.
// PCs ainda sem categoria vão numa fileira extra no fim, para não sumirem do mapa.
const fileiras = computed(() => {
  const lista = [...(pcs.value ?? [])].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR', { numeric: true }))
  const porCategoria = ORDEM_CATEGORIAS.map((categoria) => lista.filter((pc) => pc.categoria === categoria))
  const semCategoria = lista.filter((pc) => !ORDEM_CATEGORIAS.includes(pc.categoria))
  return [...porCategoria, semCategoria].filter((fileira) => fileira.length > 0)
})

const logados = computed(() =>
  [...sessoes.value].sort((a, b) => a.pcNome.localeCompare(b.pcNome, 'pt-BR', { numeric: true })),
)

function segundosRestantes(sessao) {
  const fim = new Date(sessao.inicio).getTime() + sessao.duracaoMinutos * 60000
  return Math.max(0, Math.floor((fim - agora.value) / 1000))
}

function formatRestante(sessao) {
  const total = segundosRestantes(sessao)
  const pad = (valor) => String(valor).padStart(2, '0')
  return `${pad(Math.floor(total / 60))}:${pad(total % 60)}`
}

// Só PCs EM_USO com sessão ativa carregada abrem o modal; LIVRE/BLOQUEADO/OFFLINE não fazem nada.
function sessaoClicavel(pc) {
  return pc.status === 'EM_USO' ? sessaoPorPc.value.get(pc.nome) ?? null : null
}

function abrirAdicionarSaldo(pc) {
  const sessao = sessaoClicavel(pc)
  if (sessao) sessaoAdicionarSaldo.value = sessao
}

function quadradoClassName(status) {
  if (status === 'LIVRE') return 'border-green-500/70 bg-green-500/10'
  if (status === 'EM_USO') return 'border-purple-mid bg-purple-deep/40 shadow-[0_0_18px_rgba(144,95,168,0.35)]'
  return 'border-text-muted/20 bg-bg-panel/40 opacity-60'
}
</script>

<template>
  <h1 class="font-display text-3xl font-bold text-text-primary">PCS</h1>

  <section class="mt-8">
    <p v-if="pcs === null" class="mt-4 text-text-muted">Conectando ao status dos PCs...</p>
    <p v-else-if="pcs.length === 0" class="mt-4 text-text-muted">Nenhum PC cadastrado.</p>
    <!-- Largura limitada (~70% da área de conteúdo) para os quadrados ficarem menores. -->
    <div v-else class="mx-auto mt-4 flex max-w-[784px] flex-col gap-2 sm:gap-3">
      <div v-for="(fileira, indice) in fileiras" :key="indice" class="grid grid-cols-5 gap-2 sm:gap-3">
        <div
          v-for="pc in fileira"
          :key="pc.id"
          :role="sessaoClicavel(pc) ? 'button' : undefined"
          :tabindex="sessaoClicavel(pc) ? 0 : undefined"
          :aria-label="sessaoClicavel(pc) ? `Adicionar saldo para ${sessaoClicavel(pc).usuarioNome} (${pc.nome})` : undefined"
          :class="`flex aspect-square min-w-0 flex-col items-center justify-center gap-0.5 rounded-xl border p-1 text-center transition-colors duration-300 sm:gap-1 sm:p-1.5 ${quadradoClassName(pc.status)} ${sessaoClicavel(pc) ? 'cursor-pointer hover:border-purple-glow' : ''}`"
          @click="abrirAdicionarSaldo(pc)"
          @keydown.enter="abrirAdicionarSaldo(pc)"
        >
          <span class="max-w-full truncate font-display text-xs font-bold text-text-primary sm:text-base">{{ pc.nome }}</span>

          <span v-if="pc.status === 'LIVRE'" class="font-display text-[10px] font-semibold tracking-wide text-green-400 sm:text-xs">
            LIVRE
          </span>
          <template v-else-if="pc.status === 'EM_USO'">
            <span
              v-if="sessaoPorPc.get(pc.nome)"
              class="font-display text-sm font-bold tabular-nums text-purple-glow sm:text-xl"
            >
              {{ formatRestante(sessaoPorPc.get(pc.nome)) }}
            </span>
            <span v-else class="font-display text-[10px] font-semibold tracking-wide text-purple-glow sm:text-xs">
              EM USO
            </span>
          </template>
          <span v-else class="font-display text-[10px] font-semibold tracking-wide text-text-muted sm:text-xs">
            {{ pc.status }}
          </span>
        </div>
      </div>
    </div>
  </section>

  <section class="mt-10">
    <h2 class="font-display text-sm font-semibold tracking-wide text-text-muted">USUÁRIOS LOGADOS AGORA</h2>

    <p v-if="carregandoSessoes" class="mt-4 text-text-muted">Carregando sessões...</p>
    <p v-else-if="logados.length === 0" class="mt-4 text-text-muted">Nenhum usuário em sessão no momento.</p>
    <template v-else>
      <div class="mt-4 hidden overflow-hidden rounded-xl border border-purple-deep md:block">
        <table class="w-full text-left">
          <thead class="bg-bg-panel">
            <tr class="font-display text-sm text-text-muted">
              <th class="px-4 py-3">Nome</th>
              <th class="px-4 py-3">PC</th>
              <th class="px-4 py-3">Categoria</th>
              <th class="px-4 py-3">Tempo restante</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="sessao in logados"
              :key="sessao.id"
              class="border-t border-purple-deep/40 text-text-primary transition-colors duration-200 hover:bg-bg-panel/60"
            >
              <td class="px-4 py-3">{{ sessao.usuarioNome }}</td>
              <td class="px-4 py-3 font-display font-semibold">{{ sessao.pcNome }}</td>
              <td class="px-4 py-3 text-text-muted">{{ categoriaPorPc.get(sessao.pcNome) ?? '—' }}</td>
              <td class="px-4 py-3 font-display font-semibold tabular-nums text-purple-glow">
                {{ formatRestante(sessao) }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="mt-4 flex flex-col gap-3 md:hidden">
        <div
          v-for="sessao in logados"
          :key="sessao.id"
          class="rounded-xl border border-purple-deep bg-bg-panel p-4"
        >
          <div class="flex items-center justify-between gap-3">
            <span class="font-display font-semibold text-text-primary">{{ sessao.usuarioNome }}</span>
            <span class="font-display font-bold tabular-nums text-purple-glow">{{ formatRestante(sessao) }}</span>
          </div>
          <p class="mt-1 text-sm text-text-muted">
            {{ sessao.pcNome }} · {{ categoriaPorPc.get(sessao.pcNome) ?? '—' }}
          </p>
        </div>
      </div>
    </template>
  </section>

  <AdicionarSaldoModal :sessao="sessaoAdicionarSaldo" @close="sessaoAdicionarSaldo = null" />
</template>
