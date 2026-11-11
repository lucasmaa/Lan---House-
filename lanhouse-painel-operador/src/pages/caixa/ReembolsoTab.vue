<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../../api/client'

const router = useRouter()
// Campos numéricos guardados como texto (igual ao input controlado do React);
// a conversão para número acontece só no envio.
const usuarioId = ref('')
const valor = ref('')
const motivo = ref('')
const recargaOriginalId = ref('')
const enviando = ref(false)
const mensagemSucesso = ref('')
const erro = ref('')

watch(mensagemSucesso, (mensagem, _antiga, onCleanup) => {
  if (!mensagem) return

  const timeoutId = setTimeout(() => (mensagemSucesso.value = ''), 3000)
  onCleanup(() => clearTimeout(timeoutId))
})

async function handleSubmit() {
  erro.value = ''
  enviando.value = true

  try {
    await apiFetch('/api/reembolsos', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        usuarioId: Number(usuarioId.value),
        valor: Number(valor.value),
        motivo: motivo.value,
        recargaOriginalId: recargaOriginalId.value ? Number(recargaOriginalId.value) : null,
      }),
    })
    mensagemSucesso.value = 'Reembolso registrado com sucesso.'
    usuarioId.value = ''
    valor.value = ''
    motivo.value = ''
    recargaOriginalId.value = ''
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
      <label for="usuarioId" class="mb-1 block text-sm text-text-muted">ID do Usuário</label>
      <div
        class="flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
      >
        <input
          id="usuarioId"
          name="usuarioId"
          type="number"
          required
          placeholder="ID do usuário"
          :value="usuarioId"
          class="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          @input="usuarioId = $event.target.value"
        />
      </div>
    </div>

    <div>
      <label for="valor" class="mb-1 block text-sm text-text-muted">Valor (R$)</label>
      <div
        class="flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
      >
        <input
          id="valor"
          name="valor"
          type="number"
          step="0.01"
          min="0.01"
          required
          placeholder="0,00"
          :value="valor"
          class="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          @input="valor = $event.target.value"
        />
      </div>
    </div>

    <div>
      <label for="motivo" class="mb-1 block text-sm text-text-muted">Motivo</label>
      <div
        class="flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
      >
        <input
          id="motivo"
          v-model="motivo"
          name="motivo"
          type="text"
          required
          placeholder="Ex: recarga lançada em duplicidade"
          class="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
        />
      </div>
    </div>

    <div>
      <label for="recargaOriginalId" class="mb-1 block text-sm text-text-muted">
        ID da Recarga Original (opcional)
      </label>
      <div
        class="flex items-center rounded-lg border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
      >
        <input
          id="recargaOriginalId"
          name="recargaOriginalId"
          type="number"
          placeholder="ID da recarga original"
          :value="recargaOriginalId"
          class="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          @input="recargaOriginalId = $event.target.value"
        />
      </div>
    </div>

    <button
      type="submit"
      :disabled="enviando"
      :class="`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 rounded-lg`"
    >
      {{ enviando ? 'REGISTRANDO...' : 'REGISTRAR ESTORNO' }}
    </button>

    <p v-if="mensagemSucesso" class="text-sm text-purple-glow" role="status">
      {{ mensagemSucesso }}
    </p>

    <p v-if="erro" class="text-sm text-red-400" role="alert">
      {{ erro }}
    </p>
  </form>
</template>
