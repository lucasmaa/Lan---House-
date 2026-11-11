<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '../../api/client'
import HistoricoSessoesModal from '../../components/HistoricoSessoesModal.vue'
import EditarUsuarioModal from '../../components/EditarUsuarioModal.vue'

const router = useRouter()
const usuarios = ref([])
const termo = ref('')
const carregando = ref(true)
const erroBusca = ref('')
// Dois modais independentes: histórico (clique na linha) e edição (botão de lápis).
const usuarioSelecionado = ref(null)
const usuarioEditando = ref(null)

// Troca só o usuário editado na lista local, sem refazer a busca.
function aoSalvarUsuario(atualizado) {
  usuarios.value = usuarios.value.map((usuario) => (usuario.id === atualizado.id ? atualizado : usuario))
  usuarioEditando.value = null
}

function formatSaldo(saldo) {
  return Number(saldo).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  })
}

function formatData(dataCadastro) {
  const data = new Date(dataCadastro)
  const pad = (valor) => String(valor).padStart(2, '0')
  return `${pad(data.getDate())}/${pad(data.getMonth() + 1)}/${data.getFullYear()}`
}

function tipoBadgeClassName(tipo) {
  const classe =
    tipo === 'VIP'
      ? 'bg-purple-mid text-text-primary'
      : 'border border-purple-deep bg-bg-panel text-text-muted'
  return `inline-block rounded px-2 py-1 font-display text-xs font-semibold tracking-wide ${classe}`
}

function statusBadgeClassName(status) {
  const classe = status === 'ATIVO' ? 'text-green-400' : 'text-text-muted'
  return `text-sm font-semibold ${classe}`
}

async function buscarUsuarios() {
  carregando.value = true
  erroBusca.value = ''

  try {
    const termoLimpo = termo.value.trim()
    const dados = termoLimpo
      ? await apiFetch(`/api/usuarios/buscar?nome=${encodeURIComponent(termoLimpo)}`)
      : await apiFetch('/api/usuarios')
    usuarios.value = dados
  } catch (err) {
    if (err.semSessao) {
      router.push('/')
      return
    }
    // Erro real (API fora do ar, falha de rede...): avisa em vez de parecer lista vazia.
    usuarios.value = []
    erroBusca.value = err.status
      ? `Não foi possível carregar os usuários (${err.message}).`
      : 'Não foi possível conectar ao servidor. Verifique se o sistema está no ar e tente novamente.'
  } finally {
    carregando.value = false
  }
}

// Primeira carga imediata; depois, busca com debounce de 400ms a cada digitação.
onMounted(buscarUsuarios)

watch(termo, (_novo, _antigo, onCleanup) => {
  const timeoutId = setTimeout(buscarUsuarios, 400)
  onCleanup(() => clearTimeout(timeoutId))
})
</script>

<template>
  <div class="max-w-md">
    <div
      class="flex items-center gap-2 rounded-lg border border-purple-deep bg-bg-panel px-3 py-2 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]"
    >
      <svg
        class="h-4 w-4 shrink-0 text-text-muted"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="1.75"
        aria-hidden="true"
      >
        <circle cx="11" cy="11" r="7" />
        <path d="m20 20-3.5-3.5" />
      </svg>
      <input
        v-model="termo"
        type="text"
        placeholder="Buscar por nome..."
        class="w-full bg-transparent font-body text-sm text-text-primary placeholder:text-text-muted focus:outline-none"
      />
    </div>
  </div>

  <div class="mt-6">
    <p v-if="carregando" class="text-text-muted">Carregando usuários...</p>
    <p v-else-if="erroBusca" class="text-sm text-red-400" role="alert">{{ erroBusca }}</p>
    <p v-else-if="usuarios.length === 0" class="text-text-muted">Nenhum usuário encontrado.</p>
    <template v-else>
      <div class="hidden overflow-hidden rounded-xl border border-purple-deep md:block">
        <table class="w-full text-left">
          <thead class="bg-bg-panel">
            <tr class="font-display text-sm text-text-muted">
              <th class="px-4 py-3">Nome</th>
              <th class="px-4 py-3">E-mail</th>
              <th class="px-4 py-3">Saldo</th>
              <th class="px-4 py-3">Tipo</th>
              <th class="px-4 py-3">Status</th>
              <th class="px-4 py-3">Data de Cadastro</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="usuario in usuarios"
              :key="usuario.id"
              class="cursor-pointer border-t border-purple-deep/40 text-text-primary transition-colors duration-200 hover:bg-bg-panel/60"
              @click="usuarioSelecionado = usuario"
            >
              <td class="px-4 py-3">{{ usuario.nome }}</td>
              <td class="px-4 py-3 text-text-muted">{{ usuario.email }}</td>
              <td class="px-4 py-3">{{ formatSaldo(usuario.saldo) }}</td>
              <td class="px-4 py-3">
                <span :class="tipoBadgeClassName(usuario.tipoUsuario)">{{ usuario.tipoUsuario }}</span>
              </td>
              <td class="px-4 py-3">
                <span :class="statusBadgeClassName(usuario.statusUsuario)">{{ usuario.statusUsuario }}</span>
              </td>
              <td class="px-4 py-3 text-text-muted">
                <div class="flex items-center justify-between gap-3">
                  <span>{{ formatData(usuario.dataCadastro) }}</span>
                  <button
                    type="button"
                    :aria-label="`Editar ${usuario.nome}`"
                    title="Editar usuário"
                    class="p-1 text-text-muted transition-colors duration-200 hover:text-purple-glow"
                    @click.stop="usuarioEditando = usuario"
                  >
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" aria-hidden="true">
                      <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />
                    </svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="flex flex-col gap-4 md:hidden">
        <div
          v-for="usuario in usuarios"
          :key="usuario.id"
          class="cursor-pointer rounded-xl border border-purple-deep bg-bg-panel p-4 transition-colors duration-200 hover:bg-bg-panel/60"
          @click="usuarioSelecionado = usuario"
        >
          <div class="flex items-center justify-between gap-3">
            <span class="font-display font-semibold text-text-primary">{{ usuario.nome }}</span>
            <span :class="tipoBadgeClassName(usuario.tipoUsuario)">{{ usuario.tipoUsuario }}</span>
          </div>
          <p class="mt-1 text-sm text-text-muted">{{ usuario.email }}</p>
          <div class="mt-3 flex items-center justify-between text-sm">
            <span class="text-text-primary">{{ formatSaldo(usuario.saldo) }}</span>
            <span :class="statusBadgeClassName(usuario.statusUsuario)">{{ usuario.statusUsuario }}</span>
          </div>
          <div class="mt-2 flex items-center justify-between gap-3">
            <p class="text-xs text-text-muted">
              Cadastrado em {{ formatData(usuario.dataCadastro) }}
            </p>
            <button
              type="button"
              :aria-label="`Editar ${usuario.nome}`"
              title="Editar usuário"
              class="p-1 text-text-muted transition-colors duration-200 hover:text-purple-glow"
              @click.stop="usuarioEditando = usuario"
            >
              <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" aria-hidden="true">
                <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </template>
  </div>

  <HistoricoSessoesModal :usuario="usuarioSelecionado" @close="usuarioSelecionado = null" />
  <EditarUsuarioModal :usuario="usuarioEditando" @close="usuarioEditando = null" @salvo="aoSalvarUsuario" />
</template>
