<script setup>
import { computed } from 'vue'
import { usePcsAoVivo } from '../api/statusPcs'

// Resumo ao vivo dos PCs, vindo do Serviço de Notificações (porta 8083).
const ROTULOS = [
  { status: 'LIVRE', rotulo: 'livre', plural: 'livres' },
  { status: 'EM_USO', rotulo: 'em uso', plural: 'em uso' },
  { status: 'BLOQUEADO', rotulo: 'bloqueado', plural: 'bloqueados' },
  { status: 'OFFLINE', rotulo: 'offline', plural: 'offline' },
]

const { pcs, conectado } = usePcsAoVivo()

const resumo = computed(() => {
  if (pcs.value === null) return 'PCs: aguardando...'
  if (pcs.value.length === 0) return 'PCs: nenhum cadastrado'

  const partes = ROTULOS.map(({ status, rotulo, plural }) => {
    const total = pcs.value.filter((pc) => pc.status === status).length
    return total > 0 ? `${total} ${total === 1 ? rotulo : plural}` : null
  }).filter(Boolean)

  return `PCs: ${partes.join(' · ')}`
})
</script>

<template>
  <div
    class="hidden items-center gap-2 text-xs text-text-muted md:flex"
    role="status"
    :title="conectado ? 'Status ao vivo' : 'Reconectando ao serviço de notificações...'"
  >
    <span
      class="inline-block h-2 w-2 rounded-full"
      :class="conectado ? 'bg-green-400' : 'bg-text-muted/50'"
      aria-hidden="true"
    />
    <span>{{ resumo }}</span>
  </div>
</template>
