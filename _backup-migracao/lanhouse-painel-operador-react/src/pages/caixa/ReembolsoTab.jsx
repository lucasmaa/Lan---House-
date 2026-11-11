import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../../api/client'
import { buttonClip } from '../../styles/clip'

function ReembolsoTab() {
  const navigate = useNavigate()
  const [usuarioId, setUsuarioId] = useState('')
  const [valor, setValor] = useState('')
  const [motivo, setMotivo] = useState('')
  const [recargaOriginalId, setRecargaOriginalId] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [mensagemSucesso, setMensagemSucesso] = useState('')
  const [erro, setErro] = useState('')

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
      await apiFetch('/api/reembolsos', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          usuarioId: Number(usuarioId),
          valor: Number(valor),
          motivo,
          recargaOriginalId: recargaOriginalId ? Number(recargaOriginalId) : null,
        }),
      })
      setMensagemSucesso('Reembolso registrado com sucesso.')
      setUsuarioId('')
      setValor('')
      setMotivo('')
      setRecargaOriginalId('')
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
    <form className="flex max-w-md flex-col gap-6" onSubmit={handleSubmit}>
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

      <div>
        <label htmlFor="motivo" className="mb-1 block text-sm text-text-muted">
          Motivo
        </label>
        <div className="flex items-center border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
          <input
            id="motivo"
            name="motivo"
            type="text"
            required
            placeholder="Ex: recarga lançada em duplicidade"
            value={motivo}
            onChange={(event) => setMotivo(event.target.value)}
            className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          />
        </div>
      </div>

      <div>
        <label
          htmlFor="recargaOriginalId"
          className="mb-1 block text-sm text-text-muted"
        >
          ID da Recarga Original (opcional)
        </label>
        <div className="flex items-center border border-purple-deep bg-bg-panel px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
          <input
            id="recargaOriginalId"
            name="recargaOriginalId"
            type="number"
            placeholder="ID da recarga original"
            value={recargaOriginalId}
            onChange={(event) => setRecargaOriginalId(event.target.value)}
            className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
          />
        </div>
      </div>

      <button
        type="submit"
        disabled={enviando}
        className={`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 ${buttonClip}`}
      >
        {enviando ? 'REGISTRANDO...' : 'REGISTRAR ESTORNO'}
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

export default ReembolsoTab
