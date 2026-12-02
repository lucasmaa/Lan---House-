import { useCallback, useEffect, useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/client'

function ClockIcon() {
  return (
    <svg
      className="h-10 w-10 text-purple-mid drop-shadow-[0_0_10px_rgba(201,166,224,0.55)]"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      aria-hidden="true"
    >
      <circle cx="12" cy="12" r="9.5" strokeWidth="1.25" />
      <g strokeWidth="1" strokeLinecap="round">
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(0 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(30 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(60 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(90 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(120 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(150 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(180 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(210 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(240 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(270 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(300 12 12)" />
        <line x1="12" y1="2" x2="12" y2="3.6" transform="rotate(330 12 12)" />
      </g>
      <line
        x1="12"
        y1="12"
        x2="12"
        y2="7.5"
        strokeWidth="2.25"
        strokeLinecap="round"
        transform="rotate(305 12 12)"
      />
      <line
        x1="12"
        y1="12"
        x2="12"
        y2="5"
        strokeWidth="1.25"
        strokeLinecap="round"
        transform="rotate(60 12 12)"
      />
    </svg>
  )
}

function DiamondIcon() {
  return (
    <svg className="h-7 w-9" viewBox="0 0 120 90" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="asaDiamanteIcone" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stopColor="#e8fdff" />
          <stop offset="100%" stopColor="#0e7490" />
        </linearGradient>
        <linearGradient id="centroDiamanteIcone" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#9af5ff" />
          <stop offset="100%" stopColor="#0369a1" />
        </linearGradient>
      </defs>
      <path d="M58 40 C40 36 24 28 8 14 C18 30 14 40 6 44 C18 46 24 54 24 62 C32 52 44 46 58 48 Z" fill="url(#asaDiamanteIcone)" opacity="0.95" />
      <path d="M62 40 C80 36 96 28 112 14 C102 30 106 40 114 44 C102 46 96 54 96 62 C88 52 76 46 62 48 Z" fill="url(#asaDiamanteIcone)" opacity="0.95" />
      <path d="M60 20 L76 34 L68 56 L60 78 L52 56 L44 34 Z" fill="url(#centroDiamanteIcone)" stroke="#e8fdff" strokeWidth="2" />
    </svg>
  )
}

function CrownIcon() {
  return (
    <svg className="h-7 w-9" viewBox="0 0 120 90" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient id="asaMestreIcone" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stopColor="#f3dfa0" />
          <stop offset="100%" stopColor="#b8860b" />
        </linearGradient>
        <linearGradient id="centroMestreIcone" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#d9a0ff" />
          <stop offset="100%" stopColor="#472463" />
        </linearGradient>
      </defs>
      <path d="M58 40 C40 36 24 28 8 14 C18 30 14 40 6 44 C18 46 24 54 24 62 C32 52 44 46 58 48 Z" fill="url(#asaMestreIcone)" opacity="0.95" />
      <path d="M62 40 C80 36 96 28 112 14 C102 30 106 40 114 44 C102 46 96 54 96 62 C88 52 76 46 62 48 Z" fill="url(#asaMestreIcone)" opacity="0.95" />
      <path d="M60 22 L78 30 V54 C78 68 69 76 60 80 C51 76 42 68 42 54 V30 Z" fill="url(#centroMestreIcone)" stroke="#f3dfa0" strokeWidth="2" />
      <circle cx="60" cy="48" r="6" fill="#f3dfa0" />
    </svg>
  )
}

function MoonIcon() {
  return (
    <svg
      className="h-5 w-5 text-text-primary"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      strokeLinejoin="round"
      strokeLinecap="round"
      aria-hidden="true"
    >
      <path d="M20 14.5A8.5 8.5 0 1 1 9.5 4a7 7 0 0 0 10.5 10.5z" />
    </svg>
  )
}

const CATEGORIAS_META = [
  { id: 'DIAMANTE', nome: 'Diamante', Icon: DiamondIcon },
  { id: 'MESTRE', nome: 'Mestre', Icon: CrownIcon },
]

// Ordem das opções dentro do card Corujão.
const CATEGORIAS_CORUJAO = [
  { id: 'MESTRE', nome: 'Mestre' },
  { id: 'DIAMANTE', nome: 'Diamante' },
]

function formatTempo(totalSegundos) {
  const horas = Math.floor(totalSegundos / 3600)
  const minutos = Math.floor((totalSegundos % 3600) / 60)
  const segundos = totalSegundos % 60

  const pad = (valor) => String(valor).padStart(2, '0')

  return `${pad(horas)}:${pad(minutos)}:${pad(segundos)}`
}

function formatDuracao(minutos) {
  const horas = minutos / 60
  return `${horas} ${horas === 1 ? 'hora' : 'horas'}`
}

function formatPreco(valor) {
  return `R$ ${valor.toFixed(2).replace('.', ',')}`
}

const navLinkClassName = ({ isActive }) =>
  `rounded-lg px-4 py-2 font-display text-sm font-semibold tracking-wide transition-colors duration-200 ${
    isActive
      ? 'bg-gradient-to-r from-purple-deep to-purple-mid text-text-primary'
      : 'text-text-muted hover:text-text-primary'
  }`

function calcularSegundosRestantes(sessao) {
  const fim = new Date(sessao.inicio)
  fim.setMinutes(fim.getMinutes() + sessao.duracaoMinutos)
  const diferencaMs = fim.getTime() - Date.now()
  return Math.max(0, Math.floor(diferencaMs / 1000))
}

function PacoteRow({ pacote, selecionado, onSelect }) {
  return (
    <button
      type="button"
      onClick={onSelect}
      className={`flex w-full items-center justify-between rounded-lg border px-4 py-3 text-left transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-purple-glow ${
        selecionado
          ? 'border-purple-glow bg-purple-deep/10 shadow-[0_0_16px_2px_rgba(201,166,224,0.35)]'
          : 'border-purple-deep/40 hover:border-purple-mid'
      }`}
    >
      <span className="font-body text-text-primary">
        {formatDuracao(pacote.duracao)}
      </span>
      <span className="font-display font-semibold text-purple-mid">
        {formatPreco(pacote.preco)}
      </span>
    </button>
  )
}

// Cabeçalho em degradê compartilhado pelos cards Diamante, Mestre e Corujão,
// para os três ficarem com o mesmo tamanho de ícone, fonte e espaçamento.
function CardCabecalho({ Icon, titulo }) {
  return (
    <div className="flex items-center gap-3 bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-4">
      <Icon />
      <h2 className="font-display text-lg font-bold tracking-wide text-text-primary">
        {titulo}
      </h2>
    </div>
  )
}

// `aviso` substitui as linhas enquanto os pacotes carregam ou se a busca falhar.
function CategoriaColuna({ categoria, pacotes, selecionado, onSelect, aviso }) {
  const { Icon } = categoria

  return (
    <div className="h-full overflow-hidden rounded-xl border border-purple-deep bg-bg-panel">
      <CardCabecalho Icon={Icon} titulo={categoria.nome.toUpperCase()} />
      <div className="flex flex-col gap-3 px-6 pb-6 pt-5">
        {aviso && (
          <p className="text-center text-sm text-text-muted">{aviso}</p>
        )}
        {!aviso && pacotes.length === 0 && (
          <p className="text-center text-sm text-text-muted">
            Nenhum pacote disponível nesta categoria.
          </p>
        )}
        {!aviso && pacotes.map((pacote) => (
          <PacoteRow
            key={pacote.id}
            pacote={pacote}
            selecionado={
              selecionado?.categoria === categoria.id &&
              selecionado?.pacoteId === pacote.id
            }
            onSelect={() =>
              onSelect({ categoria: categoria.id, pacoteId: pacote.id })
            }
          />
        ))}
      </div>
    </div>
  )
}

// Card do Corujão: em vez de durações, uma opção por categoria (Mestre/Diamante).
// Preço e duração ainda não foram definidos no back-end (linhas provisórias com 0),
// então mostra "Valor a definir" e o botão fica desabilitado.
function CorujaoCard({ opcoes, aviso, selecionado, onSelect }) {
  return (
    <div className="flex h-full flex-col overflow-hidden rounded-xl border border-purple-deep bg-bg-panel">
      <CardCabecalho Icon={MoonIcon} titulo="CORUJÃO" />
      <div className="flex flex-1 flex-col gap-3 px-6 pb-6 pt-5">
        {aviso && (
          <p className="text-center text-sm text-text-muted">{aviso}</p>
        )}
        {!aviso && (
          <div className="flex flex-1 flex-col justify-between gap-3">
            {opcoes.map((opcao) => {
              const ativo = selecionado === opcao.id
              return (
                <button
                  key={opcao.id}
                  type="button"
                  onClick={() => onSelect(opcao.id)}
                  className={`flex w-full items-center justify-between rounded-lg border px-4 py-3 text-left transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-purple-glow ${
                    ativo
                      ? 'border-purple-glow bg-purple-deep/10 shadow-[0_0_16px_2px_rgba(201,166,224,0.35)]'
                      : 'border-purple-deep/40 hover:border-purple-mid'
                  }`}
                >
                  <span className="font-body text-text-primary">{opcao.nome}</span>
                  <span className="font-body text-sm text-text-muted">Valor a definir</span>
                </button>
              )
            })}
          </div>
        )}

        {/* mt-auto: o botão fica no pé do card, alinhado mesmo quando o card estica. */}
        <button
          type="button"
          disabled
          className="mt-auto w-full cursor-not-allowed rounded-lg bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display text-sm font-semibold tracking-wide text-text-primary opacity-50"
        >
          DISPONÍVEL EM BREVE
        </button>
      </div>
    </div>
  )
}

function InicioPage() {
  const navigate = useNavigate()

  // --- Timer ---
  const [carregando, setCarregando] = useState(true)
  const [temSessaoAtiva, setTemSessaoAtiva] = useState(false)
  const [segundosRestantes, setSegundosRestantes] = useState(0)

  // --- Saldo --- (null = ainda carregando; '' = não foi possível carregar)
  const [saldo, setSaldo] = useState(null)

  // --- Pacotes ---
  const [selecionado, setSelecionado] = useState(null)
  const [pacotesMestre, setPacotesMestre] = useState([])
  const [pacotesDiamante, setPacotesDiamante] = useState([])
  const [carregandoPacotes, setCarregandoPacotes] = useState(true)
  const [erroCarregamento, setErroCarregamento] = useState('')
  // Incrementar refaz a busca (botão "TENTAR NOVAMENTE").
  const [tentativa, setTentativa] = useState(0)
  const [comprando, setComprando] = useState(false)
  const [erroCompra, setErroCompra] = useState('')
  const [sucessoCompra, setSucessoCompra] = useState(false)

  // --- Corujão --- (opções = categorias que têm pacote corujão no back-end)
  const [opcoesCorujao, setOpcoesCorujao] = useState([])
  const [carregandoCorujao, setCarregandoCorujao] = useState(true)
  const [erroCorujao, setErroCorujao] = useState(false)
  const [corujaoSelecionado, setCorujaoSelecionado] = useState(null)

  // Fica fora do useEffect para poder ser chamado de novo depois de uma compra.
  const carregarSaldo = useCallback(async () => {
    try {
      const usuario = await apiFetch('/api/auth/cliente/me')
      setSaldo(usuario?.saldo ?? 0)
    } catch (err) {
      if (err.status === 401) {
        navigate('/')
        return
      }
      setSaldo('')
    }
  }, [navigate])

  useEffect(() => {
    carregarSaldo()
  }, [carregarSaldo])

  useEffect(() => {
    async function carregarSessao() {
      try {
        const sessao = await apiFetch('/api/sessoes/minha-ativa')
        if (sessao) {
          setTemSessaoAtiva(true)
          setSegundosRestantes(calcularSegundosRestantes(sessao))
        }
      } catch (err) {
        if (err.status === 401) {
          navigate('/')
          return
        }
      } finally {
        setCarregando(false)
      }
    }

    carregarSessao()
  }, [navigate])

  useEffect(() => {
    if (!temSessaoAtiva) return

    const intervalId = setInterval(() => {
      setSegundosRestantes((atual) => Math.max(atual - 1, 0))
    }, 1000)

    return () => clearInterval(intervalId)
  }, [temSessaoAtiva])

  useEffect(() => {
    async function carregarPacotes() {
      setCarregandoPacotes(true)
      setErroCarregamento('')
      try {
        const [mestre, diamante] = await Promise.all([
          apiFetch('/api/pacotes/MESTRE'),
          apiFetch('/api/pacotes/DIAMANTE'),
        ])
        setPacotesMestre(mestre ?? [])
        setPacotesDiamante(diamante ?? [])
      } catch (err) {
        if (err.status === 401) {
          navigate('/')
          return
        }
        // Sem status = a requisição nem chegou (servidor fora do ar, reiniciando,
        // rede): avisa e deixa tentar de novo, em vez de mostrar colunas vazias.
        setErroCarregamento(
          err.status
            ? `Não foi possível carregar os pacotes (${err.message}).`
            : 'Não foi possível carregar os pacotes. Verifique sua conexão e tente novamente.',
        )
      } finally {
        setCarregandoPacotes(false)
      }
    }

    carregarPacotes()
  }, [navigate, tentativa])

  useEffect(() => {
    async function carregarCorujao() {
      try {
        // Uma chamada por categoria; a opção só aparece se existir pacote corujão nela.
        const respostas = await Promise.all(
          CATEGORIAS_CORUJAO.map((categoria) =>
            apiFetch(`/api/pacotes/corujao/${categoria.id}`),
          ),
        )
        setOpcoesCorujao(
          CATEGORIAS_CORUJAO.filter((_, indice) => (respostas[indice] ?? []).length > 0),
        )
      } catch (err) {
        if (err.status === 401) {
          navigate('/')
          return
        }
        setErroCorujao(true)
      } finally {
        setCarregandoCorujao(false)
      }
    }

    carregarCorujao()
  }, [navigate])

  // Esconde o "Pacote comprado!" depois de alguns segundos.
  useEffect(() => {
    if (!sucessoCompra) return

    const timeoutId = setTimeout(() => setSucessoCompra(false), 4000)
    return () => clearTimeout(timeoutId)
  }, [sucessoCompra])

  const pacotesPorCategoria = {
    MESTRE: pacotesMestre,
    DIAMANTE: pacotesDiamante,
  }

  const categoriaSelecionada = CATEGORIAS_META.find(
    (categoria) => categoria.id === selecionado?.categoria,
  )
  const pacoteSelecionado = pacotesPorCategoria[
    selecionado?.categoria
  ]?.find((pacote) => pacote.id === selecionado?.pacoteId)

  // Texto exibido dentro dos cards Diamante/Mestre no lugar das linhas.
  const avisoPacotes = carregandoPacotes
    ? 'Carregando pacotes...'
    : erroCarregamento
      ? 'Pacotes indisponíveis no momento.'
      : ''

  function selecionarPacote(novaSelecao) {
    setSelecionado(novaSelecao)
    setSucessoCompra(false)
    setErroCompra('')
  }

  async function handleComprar() {
    if (!pacoteSelecionado) return

    setErroCompra('')
    setSucessoCompra(false)
    setComprando(true)

    try {
      await apiFetch('/api/pacotes/mim', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ pacoteId: selecionado.pacoteId }),
      })
      // A compra agora acontece aqui mesmo: limpa a seleção, confirma e
      // atualiza o saldo (o valor do pacote saiu dele).
      setSelecionado(null)
      setSucessoCompra(true)
      carregarSaldo()
    } catch (err) {
      if (err.status === 401) {
        navigate('/')
        return
      }
      setErroCompra(err.message)
    } finally {
      setComprando(false)
    }
  }

  return (
    <div className="min-h-screen bg-bg-void font-body">
      <nav className="sticky top-0 z-10 border-b border-purple-deep/40 bg-bg-void px-6 py-3">
        <div className="mx-auto flex w-full max-w-5xl items-center justify-between">
          <img src="/qgx1-logo.png" alt="QGX1" className="h-8" />
          <div className="flex items-center gap-2">
            <NavLink to="/inicio" className={navLinkClassName}>
              INÍCIO
            </NavLink>
          </div>
        </div>
      </nav>

      <div className="mx-auto max-w-5xl px-4 py-12">
        {erroCarregamento && (
          <div className="mb-6 flex flex-col items-center gap-3">
            <p className="text-center text-sm text-red-400" role="alert">
              {erroCarregamento}
            </p>
            <button
              type="button"
              onClick={() => setTentativa((valor) => valor + 1)}
              className="rounded-lg border border-purple-mid px-6 py-2 font-display text-sm font-semibold tracking-wide text-text-primary transition-colors duration-200 hover:bg-purple-deep/40"
            >
              TENTAR NOVAMENTE
            </button>
          </div>
        )}

        {/*
          Grade 2x2: numa grade, os itens da mesma linha ficam com a mesma altura,
          então o alinhamento é automático (não depende de acertar padding à mão).
            Linha 1: Diamante | Timer + Saldo
            Linha 2: Mestre   | Corujão
            Linha 3: Compra   | —
          No celular vira uma coluna só; as classes order-* põem Timer/Saldo no topo
          e o COMPRAR logo abaixo dos pacotes que ele compra.
        */}
        <div className="grid grid-cols-1 gap-x-8 gap-y-6 md:grid-cols-2">
          <div className="order-2 md:order-none">
            <CategoriaColuna
              categoria={CATEGORIAS_META[0]}
              pacotes={pacotesPorCategoria[CATEGORIAS_META[0].id]}
              selecionado={selecionado}
              onSelect={selecionarPacote}
              aviso={avisoPacotes}
            />
          </div>

          {/* Timer e, logo abaixo, o Saldo. O Timer estica (flex-1) se o Diamante for mais alto. */}
          <div className="order-1 flex flex-col gap-3 md:order-none">
            <div className="flex flex-1 flex-col justify-center overflow-hidden rounded-xl border border-purple-deep bg-bg-panel">
              <div className="flex flex-col items-center gap-2 px-4 pb-4 pt-4">
                <ClockIcon />
                <h2 className="font-display text-base font-bold tracking-wide text-text-primary">
                  TIMER
                </h2>
                <div className="w-full rounded-lg border border-purple-deep px-3 py-2 text-center">
                  {!carregando && !temSessaoAtiva ? (
                    <span className="font-body text-text-muted">
                      Nenhuma sessão ativa no momento.
                    </span>
                  ) : (
                    <span className="font-display text-2xl font-bold tracking-widest text-purple-mid">
                      {formatTempo(segundosRestantes)}
                    </span>
                  )}
                </div>
              </div>
            </div>

            <div className="rounded-xl border border-purple-deep bg-bg-panel px-4 py-3 text-center">
              <h2 className="font-display text-base font-bold tracking-wide text-text-primary">
                SALDO
              </h2>
              <div className="mt-2 rounded-lg border border-purple-deep px-3 py-2">
                {saldo === null ? (
                  <span className="font-body text-text-muted">Carregando...</span>
                ) : saldo === '' ? (
                  <span className="text-sm text-red-400" role="alert">
                    Não foi possível carregar o saldo.
                  </span>
                ) : (
                  <span className="font-display text-xl font-bold tracking-wide text-purple-mid">
                    {Number(saldo).toLocaleString('pt-BR', {
                      style: 'currency',
                      currency: 'BRL',
                    })}
                  </span>
                )}
              </div>
            </div>
          </div>

          <div className="order-3 md:order-none">
            <CategoriaColuna
              categoria={CATEGORIAS_META[1]}
              pacotes={pacotesPorCategoria[CATEGORIAS_META[1].id]}
              selecionado={selecionado}
              onSelect={selecionarPacote}
              aviso={avisoPacotes}
            />
          </div>

          <div className="order-5 md:order-none">
            <CorujaoCard
              opcoes={opcoesCorujao}
              aviso={
                carregandoCorujao
                  ? 'Carregando...'
                  : erroCorujao
                    ? 'Não foi possível carregar o corujão.'
                    : opcoesCorujao.length === 0
                      ? 'Nenhuma opção de corujão no momento.'
                      : ''
              }
              selecionado={corujaoSelecionado}
              onSelect={setCorujaoSelecionado}
            />
          </div>

          {/* Compra dos pacotes normais, embaixo da coluna Diamante/Mestre. */}
          <div className="order-4 flex flex-col items-center md:order-none">
            {pacoteSelecionado && (
              <p className="mb-4 text-center font-body text-text-muted">
                {formatDuracao(pacoteSelecionado.duracao)} —{' '}
                {formatPreco(pacoteSelecionado.preco)}
              </p>
            )}
            <button
              type="button"
              onClick={handleComprar}
              disabled={!pacoteSelecionado || comprando}
              className="w-full rounded-lg bg-gradient-to-r from-purple-deep to-purple-mid px-6 py-3 font-display font-semibold tracking-wide text-text-primary transition-shadow duration-200 hover:shadow-[0_0_24px_4px_rgba(201,166,224,0.45)] focus:outline-none focus:shadow-[0_0_0_3px_rgba(201,166,224,0.45)] disabled:cursor-not-allowed disabled:opacity-40 disabled:hover:shadow-none"
            >
              {comprando ? 'COMPRANDO...' : 'COMPRAR'}
            </button>

            {sucessoCompra && (
              <p className="mt-4 font-body text-sm text-purple-glow" role="status">
                Pacote comprado!
              </p>
            )}

            {erroCompra && (
              <p className="mt-4 text-sm text-red-400" role="alert">
                {erroCompra}
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}

export default InicioPage
