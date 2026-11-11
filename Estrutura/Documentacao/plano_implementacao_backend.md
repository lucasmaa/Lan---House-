# Plano de Implementação — Back-end Lan House

Checklist completo do que falta construir no back-end (Spring Boot), organizado por módulo e
referenciando os IDs do *Documento de Requisitos e Especificações v1.1*. Serve como guia de
"o que fazer" — a explicação de *como* estruturar cada parte está no documento
`estrutura_backend_lanhouse.md`.

---

## 1. O que já está pronto

- [x] Setup do projeto Maven (Spring Boot 3.3.4, Java 21)
- [x] Entidade `PC` + enum `StatusPC`
- [x] `PcRepository`, `PcService`, `PcController` (leitura via REST)
- [x] `PcWebSocketHandler` — conexão do agente, registro por nome/IP (RF01), status LIVRE/OFFLINE (RF02, RF03), identificação por query string (RF17)
- [x] Métodos `enviarUnlock()` / `enviarLock()` prontos no handler (ainda não chamados por ninguém — isso acontece no passo da Sessão)
- [x] `GlobalExceptionHandler`, `CorsConfig`

---

## 2. O que falta, por módulo

### 2.1 Usuário (RF24, RF25, RF26, RF31)

- [x] Entidade `Usuario` (nome, email, dataNascimento, saldo, tipo, status, dataCadastro — ver seção 3.3 do doc de arquitetura)
- [x] Enums `TipoUsuario` (NORMAL, VIP) e `StatusUsuario` (ATIVO, INATIVO)
- [x] `UsuarioRepository`
- [x] `UsuarioService` com:
  - Listagem completa (RF24)
  - Busca por nome (RF25)
  - Cálculo de maioridade a partir de `dataNascimento` (usado no RF31)
- [x] `UsuarioController`:
  - `GET /api/usuarios`
  - `GET /api/usuarios?nome={busca}`
  - `GET /api/usuarios/{id}`
  - `POST /api/usuarios` (cadastro)

### 2.2 Sessão — núcleo do sistema (RF06 a RF13, RN01 a RN08)

Esse é o módulo mais delicado porque envolve timer e integração com o WebSocket handler.
Sugestão de sub-tarefas na ordem:

- [x] Entidade `Sessao` (pc, usuario, inicio, fim, duracaoMinutos, valorTotal, ativa)
- [ ] `SessaoRepository`, incluindo query `findByPcAndAtivaTrue` (necessária pra RN02)
- [ ] `SessaoService.abrirSessao(pcId, usuarioId, duracaoMinutos)`:
  - Validar que o PC está `LIVRE` antes de abrir (RN05) — senão lançar `EstadoInvalidoException`
  - Validar que não existe sessão ativa nesse PC (RN02)
  - Persistir a sessão no banco **antes** de desbloquear (RN03)
  - Chamar `pcWebSocketHandler.enviarUnlock(nomePc, duracaoMinutos)` (RF15)
  - Atualizar status do PC para `EM_USO`
  - Agendar o encerramento automático com `ScheduledFuture` (RF08)
- [ ] `SessaoService.encerrarSessao(sessaoId)` — usado tanto no encerramento manual (RF09) quanto automático (RF08):
  - Bloquear o PC **antes** de atualizar o banco (RN04) — `pcWebSocketHandler.enviarLock(nomePc)`
  - Cancelar o `ScheduledFuture` pendente, se houver, pra evitar bloqueio duplo (RN07)
  - Calcular `valorTotal` com base na duração **real** (RN08), não na contratada
  - Marcar `ativa = false`, gravar `fim`
  - Atualizar status do PC para `BLOQUEADO`
- [ ] `SessaoService.adicionarTempo(sessaoId, minutosExtra)` (RF12) — reagendar o `ScheduledFuture`
- [ ] Cálculo de `valorTotal` usando a tarifa configurada em `application.yml` (RF11)
- [ ] `SessaoController`:
  - `POST /api/sessoes/abrir`
  - `POST /api/sessoes/encerrar/{id}`
  - `POST /api/sessoes/{id}/adicionar-tempo`
  - `GET /api/sessoes/ativas` (RF30)
  - `GET /api/sessoes/historico` (RF13)
  - `GET /api/sessoes/historico/usuario/{id}` (RF26)
- [ ] Endpoint/consulta que devolve, para uma sessão ativa: usuário logado, horário previsto de término, se é maior/menor de idade (RF31) — pode ser um campo a mais no DTO de sessão ativa

> **RN06** (agente cai mas o timer continua no servidor) já é garantido de graça se o timer
> nunca depender do WebSocket estar aberto — só confirme que `enviarLock`/`enviarUnlock` não
> lançam exceção fatal quando o agente está desconectado (o handler atual já trata isso e
> apenas loga um aviso).

### 2.3 Financeiro — Recarga e Reembolso (RF27, RF28, RF29, RF32)

- [ ] Entidade `Recarga` (usuario, valor, dataHora, operador)
- [ ] Entidade `Reembolso` (usuario, valor, motivo, dataHora, recargaOriginal opcional)
- [ ] `RecargaService.adicionarSaldo(usuarioId, valor)` — soma no `saldo` do `Usuario` (RF27)
- [ ] `ReembolsoService.estornar(usuarioId, valor, motivo)` — subtrai do `saldo` do `Usuario` (RF28)
- [ ] `RecargaController` / `ReembolsoController`:
  - `POST /api/recargas`
  - `POST /api/reembolsos`
  - `GET /api/reembolsos` (RF29)
- [ ] `GET /api/financeiro/receita-dia` — soma de recargas menos reembolsos do dia corrente (RF32)

### 2.4 Comunicação WebSocket — complementos (RF15, RF16, RNF01, RNF04)

- [ ] Ligar `enviarUnlock`/`enviarLock` ao `SessaoService` (feito junto com o módulo 2.2)
- [ ] Tratar `HEARTBEAT` opcional vindo do agente, se decidir implementar (seção 5.3 do doc de requisitos)
- [ ] Ao reconectar um agente que já tinha PC com sessão ativa no banco, sincronizar o estado
  (reenviar o tempo restante) — cobre a "sincronização" citada na RNF04

### 2.5 Requisitos não funcionais a garantir

| RNF | O que fazer |
|---|---|
| RNF01 (latência < 500ms) | Evitar lógica pesada no `enviarUnlock`/`enviarLock`; são só envios de texto, já deve estar OK |
| RNF02 (30+ PCs simultâneos) | Nenhuma ação extra agora — revisar se `ConcurrentHashMap` do handler aguenta escala ao testar |
| RNF03 (painel atualiza em até 2s) | Definir se o painel vai fazer polling do REST a cada X segundos ou se o back-end vai expor um segundo canal WebSocket pro operador — **decisão em aberto**, ver seção 3 |
| RNF05 (recuperar sessões ativas ao reiniciar o servidor) | No `@PostConstruct` ou `ApplicationRunner`, buscar sessões com `ativa = true` no banco e reagendar os `ScheduledFuture` restantes |
| RNF06 (timer só no servidor) | Já garantido pela arquitetura do módulo 2.2 — não expor endpoint que deixe o agente controlar tempo |
| RNF07 (autenticação do operador) | Ver seção 2.6 abaixo |
| RNF08 (bloqueio de atalhos de teclado) | Isso é responsabilidade do **Agente Cliente**, não do back-end Spring — fora do escopo deste servidor |
| RNF09 (WebSocket só na LAN) | Ajustar `setAllowedOrigins` do `WebSocketConfig` e configuração de rede/firewall na hora do deploy |
| RNF11 (logs de operações críticas) | Adicionar `log.info(...)` nos pontos-chave do `SessaoService` (abertura, encerramento, bloqueio, desbloqueio, erro de conexão) |
| RNF12 (JavaDoc) | Ir documentando classes/métodos públicos conforme cria |

### 2.6 Autenticação e autorização (RNF07, RN09)

Hoje o projeto não tem nenhuma segurança implementada — qualquer um que souber a URL acessa
os endpoints. Isso precisa entrar antes de ir pra produção:

- [ ] Adicionar `spring-boot-starter-security` ao `pom.xml`
- [ ] Decidir mecanismo: sessão HTTP simples ou JWT (ponto em aberto no doc original — decisão pendente)
- [ ] Entidade de Operador/login (separada de `Usuario`, que é o cliente da lan house)
- [ ] Restringir as telas de usuários e caixa ao perfil ADM (RN09)

---

## 3. Ordem recomendada de execução

1. **Usuário** (módulo 2.1) — sem dependências, rápido de fazer e testar
2. **Sessão** (módulo 2.2) — a parte mais importante e mais arriscada; fazer com calma, testando cada método isoladamente antes de plugar o WebSocket
3. **Financeiro** (módulo 2.3) — depende só de Usuário, pode ser feito em paralelo com o item 2 se quiser variar
4. **RNF05** (recuperação de sessões ao reiniciar) — só faz sentido depois que Sessão existir
5. **Autenticação** (módulo 2.6) — antes de expor o sistema fora da sua máquina de desenvolvimento
6. **Logs e ajustes finos de RNF** — ao longo do caminho, não precisa ser um passo isolado

---

## 4. Decisões pendentes que valem a pena resolver logo

Essas são as mesmas "pontos em aberto" do documento original, mas já ligadas às tarefas que elas bloqueiam:

| Decisão | Bloqueia |
|---|---|
| Valor da tarifa/hora fixo ou configurável por tela? | Cálculo de `valorTotal` na Sessão (RF11) |
| JWT ou sessão HTTP pro operador? | Módulo 2.6 |
| Painel atualiza por polling REST ou por WebSocket próprio? | RNF03 |
| Existe entidade separada de Operador (login) ou o campo `operador` em Recarga continua String? | Módulo 2.3 e 2.6 |
| Tecnologia do Agente Cliente (RF18-23) | Fora deste back-end, mas define o protocolo de mensagens que o `PcWebSocketHandler` precisa aceitar |

---

*Documento vivo — marque os checkboxes conforme for implementando.*
