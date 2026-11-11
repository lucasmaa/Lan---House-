import { NavLink } from 'react-router-dom'

const navLinkClassName = ({ isActive }) =>
  `px-4 py-2 font-display text-sm font-semibold tracking-wide transition-colors duration-200 ${
    isActive
      ? 'bg-gradient-to-r from-purple-deep to-purple-mid text-text-primary'
      : 'text-text-muted hover:text-text-primary'
  }`

export default function PainelLayout({ children }) {
  return (
    <div className="min-h-screen bg-bg-void font-body">
      <nav className="sticky top-0 z-10 border-b border-purple-deep/40 bg-bg-void px-6 py-3">
        <div className="mx-auto flex w-full max-w-6xl items-center justify-between">
          <img src="/qgx1-logo.png" alt="QGX1" className="h-8" />
          <div className="flex items-center gap-2">
            <NavLink to="/painel/usuarios" className={navLinkClassName}>
              USUÁRIOS
            </NavLink>
            <NavLink to="/painel/caixa" className={navLinkClassName}>
              CAIXA
            </NavLink>
          </div>
        </div>
      </nav>

      <main className="mx-auto w-full max-w-6xl px-4 py-10">{children}</main>
    </div>
  )
}
