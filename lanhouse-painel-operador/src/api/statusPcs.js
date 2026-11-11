import { onMounted, onUnmounted, ref } from 'vue'

// O status dos PCs vem direto do Serviço de Notificações (sem passar pelo gateway).
const NOTIFICACOES_URL = 'ws://localhost:8083/ws/status-pcs'
const ESPERA_RECONEXAO_MS = 3000

// Abre a conexão e chama `onPcs(lista)` a cada atualização recebida e
// `onConexao(conectado)` quando a conexão abre ou cai. Se cair, tenta de
// novo sozinho. Devolve uma função que encerra tudo (usar ao desmontar).
export function conectarStatusPcs({ onPcs, onConexao }) {
  let socket = null
  let timeoutReconexao = null
  let encerrado = false

  function conectar() {
    socket = new WebSocket(NOTIFICACOES_URL)

    socket.onopen = () => onConexao(true)

    socket.onmessage = (evento) => {
      try {
        const mensagem = JSON.parse(evento.data)
        if (mensagem?.tipo === 'STATUS_PCS') {
          onPcs(mensagem.pcs)
        }
      } catch {
        // mensagem fora do formato esperado: ignora
      }
    }

    socket.onclose = () => {
      onConexao(false)
      if (!encerrado) {
        timeoutReconexao = setTimeout(conectar, ESPERA_RECONEXAO_MS)
      }
    }
  }

  conectar()

  return () => {
    encerrado = true
    clearTimeout(timeoutReconexao)
    socket?.close()
  }
}

// Estado compartilhado: todos os componentes que usam usePcsAoVivo() leem a
// mesma lista, vinda de uma única conexão. A conexão abre com o primeiro
// componente montado e fecha quando o último desmonta.
const pcs = ref(null)
const conectado = ref(false)
let usuarios = 0
let desconectar = null

export function usePcsAoVivo() {
  onMounted(() => {
    usuarios += 1
    if (usuarios === 1) {
      desconectar = conectarStatusPcs({
        onPcs: (lista) => {
          pcs.value = lista
        },
        onConexao: (aberta) => {
          conectado.value = aberta
        },
      })
    }
  })

  onUnmounted(() => {
    usuarios -= 1
    if (usuarios === 0) {
      desconectar?.()
      desconectar = null
    }
  })

  return { pcs, conectado }
}
