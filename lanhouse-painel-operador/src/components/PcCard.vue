<script setup>
import { computed } from 'vue'

const props = defineProps({
  pc: { type: Object, required: true },
  tempoRestante: { type: String, default: null },
  clicavel: { type: Boolean, default: false },
})

defineEmits(['clicar'])

const temaClasse = computed(() => {
  if (props.pc.categoria === 'MESTRE') return 'tema-mestre'
  if (props.pc.categoria === 'DIAMANTE') return 'tema-diamante'
  return 'tema-neutro'
})

const subtitulo = computed(() => {
  if (props.pc.categoria === 'MESTRE') return 'Categoria Elite'
  if (props.pc.categoria === 'DIAMANTE') return 'Categoria Premium'
  return 'Sem categoria'
})

const estadoClasse = computed(() => {
  if (props.pc.status === 'LIVRE') return 'estado-livre'
  if (props.pc.status === 'EM_USO') return 'estado-emuso'
  return 'estado-apagado'
})

const statusTexto = computed(() => {
  if (props.pc.status === 'EM_USO') return props.tempoRestante ?? 'EM USO'
  return props.pc.status
})
</script>

<template>
  <div
    class="card-pc"
    :class="[temaClasse, estadoClasse]"
    :role="clicavel ? 'button' : undefined"
    :tabindex="clicavel ? 0 : undefined"
    @click="clicavel && $emit('clicar')"
    @keydown.enter="clicavel && $emit('clicar')"
  >
    <div class="moldura">
      <svg class="brasao" viewBox="0 0 120 90" fill="none" xmlns="http://www.w3.org/2000/svg">
        <defs>
          <linearGradient id="asa" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="var(--cor-clara)" />
            <stop offset="100%" stop-color="var(--cor-escura)" />
          </linearGradient>
          <linearGradient id="centro" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="var(--centro-clara)" />
            <stop offset="100%" stop-color="var(--centro-escura)" />
          </linearGradient>
        </defs>
        <path d="M58 40 C40 36 24 28 8 14 C18 30 14 40 6 44 C18 46 24 54 24 62 C32 52 44 46 58 48 Z" fill="url(#asa)" opacity="0.95" />
        <path d="M62 40 C80 36 96 28 112 14 C102 30 106 40 114 44 C102 46 96 54 96 62 C88 52 76 46 62 48 Z" fill="url(#asa)" opacity="0.95" />
        <path
          v-if="pc.categoria === 'DIAMANTE'"
          d="M60 20 L76 34 L68 56 L60 78 L52 56 L44 34 Z"
          fill="url(#centro)" stroke="var(--cor-clara)" stroke-width="2"
        />
        <path
          v-else
          d="M60 22 L78 30 V54 C78 68 69 76 60 80 C51 76 42 68 42 54 V30 Z"
          fill="url(#centro)" stroke="var(--cor-clara)" stroke-width="2"
        />
        <circle v-if="pc.categoria !== 'DIAMANTE'" cx="60" cy="48" r="6" fill="var(--cor-clara)" />
      </svg>

      <span class="nome">{{ pc.nome }}</span>
      <span class="categoria">{{ pc.categoria ?? 'SEM CATEGORIA' }}</span>
      <span class="divisor" />
      <span class="status">{{ statusTexto }}</span>
      <span class="subtitulo">{{ subtitulo }}</span>
    </div>
    <span class="gema" />
  </div>
</template>

<style scoped>
* { box-sizing: border-box; }

.card-pc {
  position: relative;
  width: 100%;
  aspect-ratio: 3 / 4;
  border-radius: 14px;
  padding: 3px;
  font-family: inherit;
  transition: transform .25s ease, filter .25s ease;
}
.card-pc.estado-livre:hover { transform: translateY(-6px) scale(1.03); cursor: default; }

.tema-mestre { background: linear-gradient(160deg, #f5d57a 0%, #b8860b 35%, #4a2f0a 60%, #f5d57a 100%);
  --cor-clara: #f3dfa0; --cor-escura: #b8860b; --centro-clara: #d9a0ff; --centro-escura: #472463; }
.tema-diamante { background: linear-gradient(160deg, #d8fbff 0%, #22c1d6 35%, #0a3a46 60%, #d8fbff 100%);
  --cor-clara: #e8fdff; --cor-escura: #0e7490; --centro-clara: #9af5ff; --centro-escura: #0369a1; }
.tema-neutro { background: linear-gradient(160deg, #905FA8 0%, #472463 60%, #150F24 100%);
  --cor-clara: #C9A6E0; --cor-escura: #472463; --centro-clara: #C9A6E0; --centro-escura: #472463; }

.estado-apagado { filter: grayscale(75%) brightness(.55); }
.estado-emuso { filter: saturate(1.15); }

.moldura {
  position: relative;
  height: 100%;
  border-radius: 11px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14% 8% 18%;
  box-shadow: inset 0 0 0 1px rgba(255,255,255,0.25), inset 0 2px 12px rgba(0,0,0,0.6);
}
.tema-mestre .moldura { background: radial-gradient(circle at 50% 18%, rgba(201,166,224,0.35) 0%, rgba(71,36,99,0) 55%), linear-gradient(165deg, #472463 0%, #905FA8 40%, #150F24 100%); }
.tema-diamante .moldura { background: radial-gradient(circle at 50% 18%, rgba(140,245,255,0.35) 0%, rgba(10,60,80,0) 55%), linear-gradient(165deg, #042b36 0%, #0b5368 40%, #021a21 100%); }
.tema-neutro .moldura { background: linear-gradient(165deg, #2a1640 0%, #150F24 100%); }

.moldura::before {
  content: '';
  position: absolute;
  inset: 5px;
  border-radius: 8px;
  border: 1px solid rgba(255,255,255,0.18);
  pointer-events: none;
}

.brasao { width: 42%; height: auto; margin-bottom: 4%; filter: drop-shadow(0 0 8px var(--cor-clara)); }

.nome { font-weight: 800; font-size: clamp(14px, 6cqw, 22px); letter-spacing: .5px; color: var(--cor-clara); text-shadow: 0 0 10px var(--cor-clara); text-align: center; }
.categoria { font-size: clamp(9px, 2.6cqw, 12px); font-weight: 700; letter-spacing: 2px; margin-top: 2px; text-transform: uppercase; opacity: .85; color: var(--cor-clara); }
.divisor { width: 55%; height: 1px; margin: 8% 0 6%; background: linear-gradient(90deg, transparent, var(--cor-clara), transparent); opacity: .6; }
.status { font-size: clamp(11px, 3.2cqw, 15px); font-weight: 700; letter-spacing: .5px; }
.estado-livre .status { color: #4ade80; text-shadow: 0 0 8px rgba(74,222,128,.6); }
.estado-emuso .status { color: #e9b8ff; text-shadow: 0 0 8px rgba(233,184,255,.6); }
.estado-apagado .status { color: #f87171; }
.subtitulo { margin-top: auto; padding-top: 6%; font-size: clamp(8px, 2.2cqw, 10.5px); letter-spacing: 1.5px; opacity: .75; text-transform: uppercase; color: var(--cor-clara); white-space: nowrap; }

.gema {
  position: absolute;
  bottom: -9px; left: 50%;
  transform: translateX(-50%) rotate(45deg);
  width: 16px; height: 16px;
  border-radius: 3px;
  background: linear-gradient(135deg, var(--cor-clara), var(--cor-escura));
  box-shadow: 0 0 10px var(--cor-clara), inset -2px -2px 4px rgba(0,0,0,.35), inset 2px 2px 4px rgba(255,255,255,.5);
  z-index: 5;
}
</style>
