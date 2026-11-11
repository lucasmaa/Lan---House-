import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../../api/client'
import { cardClip } from '../../styles/clip'

function pad(valor) {
  return String(valor).padStart(2, '0')
}

function formatHorarioTermino(sessao) {
  const inicio = new Date(sessao.inicio)
  const fim = new Date(inicio.getTime() + sessao.duracaoMinutos * 60000)
  return `${pad(fim.getHours())}:${pad(fim.getMinutes())}`
}

function IdadeBadge({ maiorDeIdade }) {
  const classe = maiorDeIdade
    ? 'bg-purple-deep text-text-primary'
    : 'bg-red-900/60 text-text-primary'

  return (
    <span
      className={`inline-block px-2 py-1 font-display text-xs font-semibold tracking-wide ${classe}`}
    >
      {maiorDeIdade ? 'MAIOR DE IDADE' : 'MENOR DE IDADE'}
    </span>
  )
}

function SessaoAtivaTab() {
  const navigate = useNavigate()
  const [sessoes, setSessoes] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [encerrandoId, setEncerrandoId] = useState(null)
  const [confirmacao, setConfirmacao] = useState('')

  useEffect(() => {
    async function carregarSessoes() {
      try {
        const dados = await apiFetch('/api/sessoes/ativas')
        setSessoes(dados)
      } catch (err) {
        if (err.status === 401) {
          navigate('/')
          return
        }
      } finally {
        setCarregando(false)
      }
    }

    carregarSessoes()
  }, [navigate])

  useEffect(() => {
    if (!confirmacao) return

    const timeoutId = setTimeout(() => setConfirmacao(''), 2000)
    return () => clearTimeout(timeoutId)
  }, [confirmacao])

  async function handleEncerrar(sessaoId) {
    setEncerrandoId(sessaoId)

    try {
      await apiFetch(`/api/sessoes/encerrar/${sessaoId}`, { method: 'POST' })
      setSessoes((atual) => atual.filter((sessao) => sessao.id !== sessaoId))
      setConfirmacao('Sessão encerrada.')
    } catch (err) {
      if (err.status === 401) {
        navigate('/')
        return
      }
    } finally {
      setEncerrandoId(null)
    }
  }

  if (carregando) {
    return <p className="text-text-muted">Carregando sessões...</p>
  }

  if (sessoes.length === 0) {
    return <p className="text-text-muted">Nenhum PC em uso no momento.</p>
  }

  return (
    <div>
      {confirmacao && (
        <p className="mb-4 text-sm text-purple-glow" role="status">
          {confirmacao}
        </p>
      )}

      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {sessoes.map((sessao) => (
          <div
            key={sessao.id}
            className={`border border-purple-deep bg-bg-panel p-6 ${cardClip}`}
          >
            <div className="flex items-start justify-between gap-3">
              <h2 className="font-display text-xl font-bold text-text-primary">
                {sessao.pcNome}
              </h2>
              <IdadeBadge maiorDeIdade={sessao.maiorDeIdade} />
            </div>

            <p className="mt-2 text-text-muted">{sessao.usuarioNome}</p>

            <p className="mt-4 text-sm text-text-muted">
              Término previsto:{' '}
              <span className="font-display font-semibold text-text-primary">
                {formatHorarioTermino(sessao)}
              </span>
            </p>

            <button
              type="button"
              disabled={encerrandoId === sessao.id}
              onClick={() => handleEncerrar(sessao.id)}
              className="mt-6 w-full border border-red-500 py-2 font-display text-sm font-semibold tracking-wide text-red-400 transition-colors duration-200 hover:bg-red-500/10 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {encerrandoId === sessao.id ? 'ENCERRANDO...' : 'ENCERRAR SESSÃO'}
            </button>
          </div>
        ))}
      </div>
    </div>
  )
}

export default SessaoAtivaTab
