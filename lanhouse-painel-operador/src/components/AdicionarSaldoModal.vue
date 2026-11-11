<script setup>
import { onUnmounted } from 'vue'
import RecargaForm from './RecargaForm.vue'

// Sessão ativa do PC clicado no mapa ({ pcNome, usuarioId, usuarioNome, ... }) ou null.
const props = defineProps({
  sessao: { type: Object, default: null },
})
const emit = defineEmits(['close'])

// Tempo para a mensagem de confirmação aparecer antes de o modal fechar sozinho.
const FECHAR_APOS_SUCESSO_MS = 1500
let fecharId = null

function aoAdicionarSaldo() {
  clearTimeout(fecharId)
  fecharId = setTimeout(() => emit('close'), FECHAR_APOS_SUCESSO_MS)
}

function fechar() {
  clearTimeout(fecharId)
  emit('close')
}

onUnmounted(() => clearTimeout(fecharId))
</script>

<template>
  <div
    v-if="props.sessao"
    class="fixed inset-0 z-20 flex items-center justify-center bg-black/70 px-4"
    @click="fechar"
  >
    <div
      class="w-full max-w-md max-h-[80vh] overflow-y-auto rounded-2xl border border-purple-deep bg-bg-panel"
      @click.stop
    >
      <div class="flex items-start justify-between gap-4 px-6 pb-4 pt-6">
        <div>
          <h2 class="font-display text-xl font-bold text-text-primary">Adicionar Saldo</h2>
          <p class="mt-1 text-text-muted">{{ props.sessao.pcNome }}</p>
        </div>
        <button
          type="button"
          aria-label="Fechar"
          class="text-text-muted transition-colors duration-200 hover:text-text-primary"
          @click="fechar"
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
        <!-- :key recria o formulário (campos limpos) a cada sessão diferente aberta. -->
        <RecargaForm
          :key="props.sessao.id"
          :usuario-id="props.sessao.usuarioId"
          :usuario-nome="props.sessao.usuarioNome"
          @sucesso="aoAdicionarSaldo"
        />
      </div>
    </div>
  </div>
</template>
