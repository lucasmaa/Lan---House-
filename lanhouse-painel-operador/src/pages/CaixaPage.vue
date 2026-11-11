<script setup>
import { ref } from 'vue'
import RecargaTab from './caixa/RecargaTab.vue'
import ReembolsoTab from './caixa/ReembolsoTab.vue'
import UsuariosSecao from './caixa/UsuariosSecao.vue'

const abas = [
  { chave: 'recarga', rotulo: 'RECARGA' },
  { chave: 'reembolso', rotulo: 'REEMBOLSO' },
]

const abaAtiva = ref('recarga')

function abaButtonClassName(ativa) {
  return `rounded-lg px-4 py-2 font-display text-sm font-semibold tracking-wide transition-colors duration-200 ${
    ativa
      ? 'bg-gradient-to-r from-purple-deep to-purple-mid text-text-primary'
      : 'text-text-muted hover:text-text-primary'
  }`
}
</script>

<template>
  <div>
    <!-- Abas + formulário centralizados; a seção USUÁRIOS segue com largura total. -->
    <div class="mx-auto max-w-md">
      <div class="flex items-center justify-center gap-2">
        <button
          v-for="aba in abas"
          :key="aba.chave"
          type="button"
          :class="abaButtonClassName(abaAtiva === aba.chave)"
          @click="abaAtiva = aba.chave"
        >
          {{ aba.rotulo }}
        </button>
      </div>

      <div class="mt-8">
        <RecargaTab v-if="abaAtiva === 'recarga'" />
        <ReembolsoTab v-if="abaAtiva === 'reembolso'" />
      </div>
    </div>

    <!-- Seção fixa, sempre visível abaixo das abas (não é uma aba). -->
    <section class="mt-12 border-t border-purple-deep/40 pt-10">
      <h2 class="font-display text-lg font-bold text-text-primary">USUÁRIOS</h2>
      <div class="mt-6">
        <UsuariosSecao />
      </div>
    </section>
  </div>
</template>
