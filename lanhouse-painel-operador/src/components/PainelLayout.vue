<script setup>
import StatusPcsIndicador from './StatusPcsIndicador.vue'

const links = [
  { para: '/painel/usuarios', rotulo: 'PCS' },
  { para: '/painel/caixa', rotulo: 'CAIXA' },
  { para: '/painel/cadastro', rotulo: 'CADASTRO' },
]

function navLinkClassName(isActive) {
  return `rounded-lg px-4 py-2 font-display text-sm font-semibold tracking-wide transition-colors duration-200 ${
    isActive
      ? 'bg-gradient-to-r from-purple-deep to-purple-mid text-text-primary'
      : 'text-text-muted hover:text-text-primary'
  }`
}
</script>

<template>
  <div class="min-h-screen bg-bg-void font-body">
    <nav class="sticky top-0 z-10 border-b border-purple-deep/40 bg-bg-void px-6 py-3">
      <div class="mx-auto flex w-full max-w-6xl items-center justify-between">
        <div class="flex items-center gap-6">
          <img src="/qgx1-logo.png" alt="QGX1" class="h-8" />
          <StatusPcsIndicador />
        </div>
        <div class="flex items-center gap-2">
          <RouterLink
            v-for="link in links"
            :key="link.para"
            :to="link.para"
            custom
            v-slot="{ href, navigate, isActive }"
          >
            <a :href="href" :class="navLinkClassName(isActive)" @click="navigate">
              {{ link.rotulo }}
            </a>
          </RouterLink>
        </div>
      </div>
    </nav>

    <main class="mx-auto w-full max-w-6xl px-4 py-10">
      <RouterView />
    </main>
  </div>
</template>
