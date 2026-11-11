import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../../api/client'
import { buttonClip } from '../../styles/clip'

function RecargaTab() {
  const navigate = useNavigate()
  const [nomeOperador, setNomeOperador] = useState('')
  const [carregandoOperador, setCarregandoOperador] = useState(true)
  const [usuarioId, setUsuarioId] = useState('')
  const [valor, setValor] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [mensagemSucesso, setMensagemSucesso] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    async function carregarOperador() {
      try {
        const dados = await apiFetch('/api/auth/me')
        setNomeOperador(dados.nome)
      } catch (err) {
        if (err.status === 401) {
          navigate('/')
          return
        }
      } finally {
        setCarregandoOperador(false)
      }
    }

    carregarOperador()
  }, [navigate])

  useEffect(() => {
    if (!mensagemSucesso) return

    const timeoutId = setTimeout(() => setMensagemSucesso(''), 3000)
    return () => clearTimeout(timeoutId)
  }, [mensagemSucesso])

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setEnviando(true)

    try {
      await apiFetch('/api/recargas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          usuarioId: Number(usuarioId),
          valor: Number(valor),
          operador: nomeOperador,
        }),
      })
      setMensagemSucesso('Saldo adicionado com sucesso.')
      setUsuarioId('')
      setValor('')
    } catch (err) {
      if (err.status === 401) {
        navigate('/')
        return
      }
      setErro(err.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form
      className="flex max-w-md flex-col gap-6"
      onSubmit={handleSubmit}
    >
      <div>
        <label htmlFor="usuarioId" className="mb-1 block text-sm text-text-muted">
          ID do Usuário
        </label>
        <div className="flex items-center border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
          <input
            id="usuarioId"
            name="usuarioId"
            type="number"
            required
            placeholder="ID do usuário"
            value={usuarioId}
            onChange={(event) => setUsuarioId(event.target.value)}
            className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          />
        </div>
      </div>

      <div>
        <label htmlFor="valor" className="mb-1 block text-sm text-text-muted">
          Valor (R$)
        </label>
        <div className="flex items-center border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
          <input
            id="valor"
            name="valor"
            type="number"
            step="0.01"
            min="0.01"
            required
            placeholder="0,00"
            value={valor}
            onChange={(event) => setValor(event.target.value)}
            className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          />
        </div>
      </div>

      <button
        type="submit"
        disabled={enviando || carregandoOperador}
        className={`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 ${buttonClip}`}
      >
        {enviando ? 'ADICIONANDO...' : 'ADICIONAR SALDO'}
      </button>

      {mensagemSucesso && (
        <p className="text-sm text-purple-glow" role="status">
          {mensagemSucesso}
        </p>
      )}

      {erro && (
        <p className="text-sm text-red-400" role="alert">
          {erro}
        </p>
      )}
    </form>
  )
}

export default RecargaTab
