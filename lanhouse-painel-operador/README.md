# Lan House — Painel do Operador (Vue 3)

Painel do operador (caixa, usuários, histórico de sessões), em Vue 3 + Vite + Tailwind + vue-router.
Migrado do React mantendo as mesmas páginas, rotas e comportamento.

## Rodando

```bash
npm install
npm run dev      # http://localhost:5175
npm run build    # gera dist/
```

## De onde vêm os dados

- **REST** (`src/api/client.js`): `http://localhost:8080` — o **lanhouse-gateway**, que encaminha `/api/**`
  para o Serviço Núcleo. Login por cookie de sessão (`credentials: 'include'`).
- **Status dos PCs ao vivo** (`src/api/statusPcs.js`): `ws://localhost:8083/ws/status-pcs` — o
  **lanhouse-notificacoes**, acessado direto (sem gateway). Aparece como um resumo discreto no topo
  do painel (`StatusPcsIndicador.vue`); se o serviço cair, o painel continua funcionando e o
  indicador fica cinza enquanto tenta reconectar.

## Estrutura

```
src/
  api/client.js            wrapper de fetch (igual ao do React)
  api/statusPcs.js         conexão WebSocket com reconexão automática
  router/index.js          "/" login, "/painel" -> "/painel/usuarios", "/painel/caixa"
  components/PainelLayout.vue, HistoricoSessoesModal.vue, StatusPcsIndicador.vue
  pages/LoginPage.vue, UsuariosPage.vue, CaixaPage.vue
  pages/caixa/SessaoAtivaTab.vue, RecargaTab.vue, ReembolsoTab.vue
```
