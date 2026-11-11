import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'
import { cardClip, buttonClip } from '../styles/clip'

function MailIcon() {
  return (
    <svg
      className="h-5 w-5 text-text-muted"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      aria-hidden="true"
    >
      <rect x="3" y="5" width="18" height="14" rx="2" />
      <path d="m3 7 9 6 9-6" />
    </svg>
  )
}

function LockIcon() {
  return (
    <svg
      className="h-5 w-5 text-text-muted"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      aria-hidden="true"
    >
      <rect x="4" y="11" width="16" height="9" rx="2" />
      <path d="M8 11V7a4 4 0 0 1 8 0v4" />
    </svg>
  )
}

function LoginPage() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setCarregando(true)

    try {
      await apiFetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, senha }),
      })
      navigate('/painel/usuarios')
    } catch (err) {
      setErro(err.message)
    } finally {
      setCarregando(false)
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-bg-void px-4 py-10 font-body">
      <div className="flex w-full max-w-5xl flex-col md:flex-row">
        <div
          className={`w-full bg-bg-panel px-8 py-12 sm:px-12 md:w-[45%] ${cardClip}`}
        >
          <h1 className="font-display text-3xl font-bold text-text-primary">
            PAINEL DO OPERADOR
          </h1>
          <p className="mt-2 font-body text-text-muted">
            Acesse sua conta para gerenciar a lan house.
          </p>

          <form className="mt-10 flex flex-col gap-6" onSubmit={handleSubmit}>
            <div>
              <label htmlFor="email" className="sr-only">
                E-mail
              </label>
              <div className="flex items-center gap-3 rounded-none border border-purple-deep bg-bg-void px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
                <MailIcon />
                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  placeholder="Seu e-mail"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
                />
              </div>
            </div>

            <div>
              <label htmlFor="senha" className="sr-only">
                Senha
              </label>
              <div className="flex items-center gap-3 rounded-none border border-purple-deep bg-bg-void px-4 py-3 focus-within:border-purple-mid focus-within:shadow-[0_0_0_3px_rgba(201,166,224,0.25)]">
                <LockIcon />
                <input
                  id="senha"
                  name="senha"
                  type="password"
                  autoComplete="current-password"
                  placeholder="Senha"
                  value={senha}
                  onChange={(event) => setSenha(event.target.value)}
                  className="w-full bg-transparent font-body text-text-primary placeholder:text-text-muted focus:outline-none"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={carregando}
              className={`mt-2 w-full bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-60 ${buttonClip}`}
            >
              {carregando ? 'ENTRANDO...' : 'ENTRAR'}
            </button>

            {erro && (
              <p className="text-sm text-red-400" role="alert">
                {erro}
              </p>
            )}
          </form>
        </div>

        <div className="relative hidden overflow-hidden md:block md:w-[55%]">
          <div className="absolute inset-0 bg-[radial-gradient(circle_at_70%_50%,#472463_0%,rgba(10,7,16,0)_70%)]" />
          <div className="absolute inset-0 bg-bg-void [background:repeating-linear-gradient(135deg,rgba(201,166,224,0.04)_0px,rgba(201,166,224,0.04)_1px,transparent_1px,transparent_18px)]" />
          <div className="relative flex h-full flex-col items-center justify-center gap-8 px-10 text-center">
            <img
              src="/qgx1-logo.png"
              alt="QGX1"
              className="w-full max-w-[60%]"
            />
            <p className="font-display text-xl font-semibold text-text-primary">
              PAINEL ADMINISTRATIVO
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default LoginPage
