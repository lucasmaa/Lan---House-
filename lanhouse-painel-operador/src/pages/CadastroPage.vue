<script setup>
import { ref } from 'vue'
import UsuarioCadastroTab from './cadastro/UsuarioCadastroTab.vue'
import OperadorCadastroTab from './cadastro/OperadorCadastroTab.vue'
import AutorizacaoGerente from './cadastro/AutorizacaoGerente.vue'

const abas = [
  { chave: 'usuario', rotulo: 'USUÁRIO' },
  { chave: 'operador', rotulo: 'OPERADOR' },
]

const abaAtiva = ref('usuario')

// Credenciais do gerente que autorizou ({ email, senha }) ou null. Ficam aqui (e não
// na aba) para sobreviver à troca USUÁRIO/OPERADOR; ao sair da tela de Cadastro a
// página é desmontada, elas somem da memória e a autorização é pedida de novo.
const credenciaisGerente = ref(null)

function abaButtonClassName(ativa) {
  return `rounded-lg px-4 py-2 font-display text-sm font-semibold tracking-wide transition-colors duration-200 ${
    ativa
      ? 'bg-gradient-to-r from-purple-deep to-purple-mid text-text-primary'
      : 'text-text-muted hover:text-text-primary'
  }`
}
</script>

<template>
  <!-- Tela inteira num bloco central (os formulários já usam max-w-md por dentro). -->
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
      <UsuarioCadastroTab v-if="abaAtiva === 'usuario'" />
      <template v-if="abaAtiva === 'operador'">
        <OperadorCadastroTab v-if="credenciaisGerente" :credenciais-gerente="credenciaisGerente" />
        <AutorizacaoGerente v-else @autorizado="credenciaisGerente = $event" />
      </template>
    </div>
  </div>
</template>
