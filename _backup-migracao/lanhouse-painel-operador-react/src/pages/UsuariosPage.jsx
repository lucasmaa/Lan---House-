import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { cardClip } from '../styles/clip'
import HistoricoSessoesModal from '../components/HistoricoSessoesModal'

function SearchIcon() {
  return (
    <svg
      className="h-5 w-5 text-text-muted"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      aria-hidden="true"
    >
      <circle cx="11" cy="11" r="7" />
      <path d="m20 20-3.5-3.5" />
    </svg>
  )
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

function TipoBadge({ tipo }) {
  const classe =
    tipo === 'VIP'
      ? 'bg-purple-mid text-text-primary'
      : 'border border-purple-deep bg-bg-panel text-text-muted'

  return (
    <span
      className={`inline-block px-2 py-1 font-display text-xs font-semibold tracking-wide ${classe}`}
    >
      {tipo}
    </span>
  )
}

function StatusBadge({ status }) {
  const classe = status === 'ATIVO' ? 'text-green-400' : 'text-text-muted'

  return <span className={`text-sm font-semibold ${classe}`}>{status}</span>
}

function UsuariosPage() {
  const navigate = useNavigate()
  const [usuarios, setUsuarios] = useState([])
  const [termo, setTermo] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [usuarioSelecionado, setUsuarioSelecionado] = useState(null)
  const primeiraRenderizacao = useRef(true)

  useEffect(() => {
    async function buscarUsuarios() {
      setCarregando(true)

      try {
        const termoLimpo = termo.trim()
        const dados = termoLimpo
          ? await apiFetch(`/api/usuarios/buscar?nome=${encodeURIComponent(termoLimpo)}`)
          : await apiFetch('/api/usuarios')
        setUsuarios(dados)
      } catch (err) {
        if (err.status === 401) {
          navigate('/')
          return
        }
      } finally {
        setCarregando(false)
      }
    }

    if (primeiraRenderizacao.current) {
      primeiraRenderizacao.current = false
      buscarUsuarios()
      return
    }

    const timeoutId = setTimeout(buscarUsuarios, 400)
    return () => clearTimeout(timeoutId)
  }, [termo, navigate])

  return (
    <>
      <h1 className="font-display text-3xl font-bold text-text-primary">
        USUÁRIOS
      </h1>

      <div className="mt-6 max-w-md">
        <div className="flex items-center gap-3 border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
          <SearchIcon />
          <input
            type="text"
            placeholder="Buscar por nome..."
            value={termo}
            onChange={(event) => setTermo(event.target.value)}
            className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          />
        </div>
      </div>

      <div className="mt-8">
        {carregando ? (
          <p className="text-text-muted">Carregando usuários...</p>
        ) : usuarios.length === 0 ? (
          <p className="text-text-muted">Nenhum usuário encontrado.</p>
        ) : (
          <>
            <div
              className={`hidden overflow-hidden border border-purple-deep md:block ${cardClip}`}
            >
              <table className="w-full text-left">
                <thead className="bg-bg-panel">
                  <tr className="font-display text-sm text-text-muted">
                    <th className="px-4 py-3">Nome</th>
                    <th className="px-4 py-3">E-mail</th>
                    <th className="px-4 py-3">Saldo</th>
                    <th className="px-4 py-3">Tipo</th>
                    <th className="px-4 py-3">Status</th>
                    <th className="px-4 py-3">Data de Cadastro</th>
                  </tr>
                </thead>
                <tbody>
                  {usuarios.map((usuario) => (
                    <tr
                      key={usuario.id}
                      onClick={() => setUsuarioSelecionado(usuario)}
                      className="cursor-pointer border-t border-purple-deep/40 text-text-primary transition-colors duration-200 hover:bg-bg-panel/60"
                    >
                      <td className="px-4 py-3">{usuario.nome}</td>
                      <td className="px-4 py-3 text-text-muted">
                        {usuario.email}
                      </td>
                      <td className="px-4 py-3">{formatSaldo(usuario.saldo)}</td>
                      <td className="px-4 py-3">
                        <TipoBadge tipo={usuario.tipoUsuario} />
                      </td>
                      <td className="px-4 py-3">
                        <StatusBadge status={usuario.statusUsuario} />
                      </td>
                      <td className="px-4 py-3 text-text-muted">
                        {formatData(usuario.dataCadastro)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="flex flex-col gap-4 md:hidden">
              {usuarios.map((usuario) => (
                <div
                  key={usuario.id}
                  onClick={() => setUsuarioSelecionado(usuario)}
                  className={`cursor-pointer border border-purple-deep bg-bg-panel p-4 transition-colors duration-200 hover:bg-bg-panel/60 ${cardClip}`}
                >
                  <div className="flex items-center justify-between gap-3">
                    <span className="font-display font-semibold text-text-primary">
                      {usuario.nome}
                    </span>
                    <TipoBadge tipo={usuario.tipoUsuario} />
                  </div>
                  <p className="mt-1 text-sm text-text-muted">{usuario.email}</p>
                  <div className="mt-3 flex items-center justify-between text-sm">
                    <span className="text-text-primary">
                      {formatSaldo(usuario.saldo)}
                    </span>
                    <StatusBadge status={usuario.statusUsuario} />
                  </div>
                  <p className="mt-2 text-xs text-text-muted">
                    Cadastrado em {formatData(usuario.dataCadastro)}
                  </p>
                </div>
              ))}
            </div>
          </>
        )}
      </div>

      <HistoricoSessoesModal
        usuario={usuarioSelecionado}
        onClose={() => setUsuarioSelecionado(null)}
      />
    </>
  )
}

export default UsuariosPage
