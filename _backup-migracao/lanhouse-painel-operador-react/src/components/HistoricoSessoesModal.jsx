import { useEffect, useState } from 'react'
import { apiFetch } from '../api/client'
import { cardClip } from '../styles/clip'

function CloseIcon() {
  return (
    <svg
      className="h-5 w-5"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      aria-hidden="true"
    >
      <path d="M6 6l12 12M18 6 6 18" />
    </svg>
  )
}

function pad(valor) {
  return String(valor).padStart(2, '0')
}

function formatDataHora(valor) {
  const data = new Date(valor)
  return `${pad(data.getDate())}/${pad(data.getMonth() + 1)}/${data.getFullYear()} ${pad(
    data.getHours(),
  )}:${pad(data.getMinutes())}`
}

function formatDuracao(duracaoMinutos) {
  const horas = Math.floor(duracaoMinutos / 60)
  const minutos = duracaoMinutos % 60

  if (horas === 0) {
    return `${minutos}min`
  }

  return `${horas}h ${minutos}min`
}

function HistoricoSessoesModal({ usuario, onClose }) {
  const [sessoes, setSessoes] = useState([])
  const [carregando, setCarregando] = useState(true)

  useEffect(() => {
    if (!usuario) return

    async function carregarHistorico() {
      setCarregando(true)

      try {
        const dados = await apiFetch(`/api/sessoes/historico/usuario/${usuario.id}`)
        setSessoes(dados)
      } catch (err) {
        if (err.status === 401) {
          onClose()
          return
        }
      } finally {
        setCarregando(false)
      }
    }

    carregarHistorico()
  }, [usuario, onClose])

  if (!usuario) return null

  return (
    <div
      className="fixed inset-0 z-20 flex items-center justify-center bg-black/70 px-4"
      onClick={onClose}
    >
      <div
        className={`w-full max-w-2xl max-h-[80vh] overflow-y-auto border border-purple-deep bg-bg-panel ${cardClip}`}
        onClick={(event) => event.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-4 px-6 pb-4 pt-6">
          <div>
            <h2 className="font-display text-xl font-bold text-text-primary">
              Histórico de Sessões
            </h2>
            <p className="mt-1 text-text-muted">{usuario.nome}</p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Fechar"
            className="text-text-muted transition-colors duration-200 hover:text-text-primary"
          >
            <CloseIcon />
          </button>
        </div>

        <div className="px-6 pb-6">
          {carregando ? (
            <p className="text-text-muted">Carregando histórico...</p>
          ) : sessoes.length === 0 ? (
            <p className="text-text-muted">Nenhuma sessão registrada.</p>
          ) : (
            <div className="flex flex-col gap-3">
              {sessoes.map((sessao) => (
                <div
                  key={sessao.id}
                  className="border border-purple-deep/60 px-4 py-3"
                >
                  <div className="flex items-center justify-between gap-3">
                    <span className="font-display font-semibold text-text-primary">
                      {sessao.pcNome}
                    </span>
                    <span className="text-sm text-text-muted">
                      {formatDuracao(sessao.duracaoMinutos)}
                    </span>
                  </div>
                  <div className="mt-2 flex flex-col gap-1 text-sm text-text-muted sm:flex-row sm:items-center sm:gap-2">
                    <span>Início: {formatDataHora(sessao.inicio)}</span>
                    <span className="hidden sm:inline">·</span>
                    <span>
                      Fim:{' '}
                      {sessao.fim ? (
                        formatDataHora(sessao.fim)
                      ) : (
                        <span className="text-purple-glow">Em andamento</span>
                      )}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

export default HistoricoSessoesModal
