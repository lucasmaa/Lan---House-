import { useState } from 'react'
import SessaoAtivaTab from './caixa/SessaoAtivaTab'
import RecargaTab from './caixa/RecargaTab'
import ReembolsoTab from './caixa/ReembolsoTab'

const abas = [
  { chave: 'sessao', rotulo: 'SESSÃO ATIVA' },
  { chave: 'recarga', rotulo: 'RECARGA' },
  { chave: 'reembolso', rotulo: 'REEMBOLSO' },
]

function abaButtonClassName(ativa) {
  return `px-4 py-2 font-display text-sm font-semibold tracking-wide transition-colors duration-200 ${
    ativa
      ? 'bg-gradient-to-r from-purple-deep to-purple-mid text-text-primary'
      : 'text-text-muted hover:text-text-primary'
  }`
}

function CaixaPage() {
  const [abaAtiva, setAbaAtiva] = useState('sessao')

  return (
    <div>
      <h1 className="font-display text-3xl font-bold text-text-primary">
        CAIXA
      </h1>

      <div className="mt-6 flex items-center gap-2">
        {abas.map((aba) => (
          <button
            key={aba.chave}
            type="button"
            onClick={() => setAbaAtiva(aba.chave)}
            className={abaButtonClassName(abaAtiva === aba.chave)}
          >
            {aba.rotulo}
          </button>
        ))}
      </div>

      <div className="mt-8">
        {abaAtiva === 'sessao' && <SessaoAtivaTab />}
        {abaAtiva === 'recarga' && <RecargaTab />}
        {abaAtiva === 'reembolso' && <ReembolsoTab />}
      </div>
    </div>
  )
}

export default CaixaPage
