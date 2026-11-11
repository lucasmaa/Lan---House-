# Sistema de Lan House — Estrutura do Back-end

Documento técnico complementar ao *Documento de Requisitos e Especificações v1.1*.
Foco: estrutura de pacotes, modelo de dados completo, camadas e ordem de implementação.

Stack: **Java 21 + Spring Boot 3 + PostgreSQL + Spring Data JPA + Spring WebSocket**

---

## 1. Objetivo deste documento

O documento de requisitos definiu bem os atores, RFs/RNFs e a arquitetura em camadas, mas o **modelo de dados** (seção 6 do doc original) só cobre `PC` e `Sessao`. As telas do painel ADM (RF24–RF32) já citam `Usuario`, `Recarga` e `Reembolso`, que ainda não têm entidade definida — isso provavelmente é o que travou o avanço.

Este documento fecha esse modelo e detalha como organizar o código Spring Boot, para que você possa começar a programar direto, sem precisar decidir estrutura no meio do caminho.

---

## 2. Estrutura de pacotes

Pacote raiz sugerido: `com.lanhouse`

```
com.lanhouse
├── config/              # CORS, WebSocket config, segurança, beans gerais
├── controller/          # Controllers REST (camada HTTP)
├── dto/
│   ├── request/         # DTOs de entrada (o que a API recebe)
│   └── response/        # DTOs de saída (o que a API devolve)
├── model/
│   ├── entity/          # Entidades JPA
│   └── enums/           # StatusPC, TipoUsuario, StatusUsuario, StatusSessao
├── repository/          # Interfaces Spring Data JPA
├── service/
│   ├── impl/            # Implementação da lógica de negócio
├── websocket/           # Handler de conexões WebSocket dos agentes
├── exception/           # Exceções customizadas + handler global (@ControllerAdvice)
└── mapper/              # Conversão Entity <-> DTO (manual ou MapStruct)
```

**Por que separar DTO de Entity desde o início:** expor a entidade JPA direto no controller acopla o banco à API. Qualquer mudança de coluna quebra o contrato com o front-end. Vale a pena pagar esse custo de organização agora, mesmo sendo só você no projeto — principalmente porque o front (React) ainda vai ser feito e vocês vão iterar no contrato da API.

---

## 3. Modelo de dados completo

### 3.1 PC *(já definida no doc de requisitos)*

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| nome | String | único, ex: "PC-01" |
| ip | String | |
| status | Enum (StatusPC) | LIVRE, EM_USO, BLOQUEADO, OFFLINE |

### 3.2 Sessao *(já definida — sugestão de complemento)*

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| pc | PC (FK) | |
| usuario | Usuario (FK) | **novo** — necessário pro histórico do RF26 e pro RF31 (idade do usuário logado) |
| inicio | LocalDateTime | |
| fim | LocalDateTime | nullable enquanto ativa |
| duracaoMinutos | Integer | duração contratada |
| valorTotal | BigDecimal | calculado no encerramento (RN08) |
| ativa | Boolean | |

### 3.3 Usuario *(nova — cobre RF24-RF26, RF31)*

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| nome | String | |
| email | String | único |
| dataNascimento | LocalDate | necessário pro RF31 (maior/menor de idade) — mais confiável que guardar um booleano "maiorDeIdade" fixo |
| saldo | BigDecimal | atualizado por Recarga/Reembolso |
| tipo | Enum (TipoUsuario) | NORMAL, VIP |
| status | Enum (StatusUsuario) | ATIVO, INATIVO |
| dataCadastro | LocalDateTime | |

> **Ponto em aberto no doc original:** o que define "status" do usuário (RF24) ainda não foi especificado. Sugestão simples pra destravar: `ATIVO` / `INATIVO`, usado por exemplo pra suspender um usuário sem deletar o histórico dele. Pode expandir depois se surgir necessidade (ex: BLOQUEADO por inadimplência).

### 3.4 Recarga *(nova — cobre RF27, RF32)*

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| usuario | Usuario (FK) | |
| valor | BigDecimal | |
| dataHora | LocalDateTime | |
| operador | String | quem lançou (ou FK pra Usuario/Operador se houver login de operador) |

### 3.5 Reembolso *(nova — cobre RF28, RF29, RF32)*

| Atributo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| usuario | Usuario (FK) | |
| valor | BigDecimal | |
| motivo | String | |
| dataHora | LocalDateTime | |
| recargaOriginal | Recarga (FK, nullable) | referência à recarga estornada, se aplicável |

### 3.6 Enums

```
StatusPC       → LIVRE, EM_USO, BLOQUEADO, OFFLINE
TipoUsuario    → NORMAL, VIP
StatusUsuario  → ATIVO, INATIVO
```

---

## 4. Camadas — responsabilidade de cada uma

Seguindo RNF10 (arquitetura em camadas), o fluxo de uma requisição é:

```
Controller → Service → Repository → Banco
              ↓
      WebSocketHandler (quando envolve PC/agente)
```

- **Controller**: recebe o request, valida DTO (`@Valid`), delega pro service, devolve DTO de resposta. Não tem lógica de negócio.
- **Service**: onde vivem as regras de negócio (RN01–RN09). É o service de Sessão que aciona o `WebSocketHandler` para mandar `UNLOCK`/`LOCK`.
- **Repository**: interfaces `JpaRepository<Entity, Long>`, métodos de query derivada (`findByPcAndAtivaTrue`, etc.).
- **WebSocketHandler**: mantém o mapa `nome do PC → sessão WebSocket ativa`, expõe métodos `enviarUnlock(pc, minutos)` e `enviarLock(pc)` para o service usar.
- **Exception/GlobalExceptionHandler**: centraliza respostas de erro (ex: tentar abrir sessão em PC ocupado → 409 Conflict).

---

## 5. Endpoints REST — versão expandida

Complementando a seção 8 do doc de requisitos:

**Sessões**
| Método | Endpoint | Descrição |
|---|---|---|
| POST | /api/sessoes/abrir | Abre sessão (RF06, RN02, RN05) |
| POST | /api/sessoes/encerrar/{id} | Encerra manualmente (RF09) |
| POST | /api/sessoes/{id}/adicionar-tempo | Adiciona tempo à sessão ativa (RF12) |
| GET | /api/sessoes/ativas | Lista sessões ativas (RF30) |
| GET | /api/sessoes/historico | Histórico geral |
| GET | /api/sessoes/historico/usuario/{id} | Histórico por usuário (RF26) |

**PCs**
| Método | Endpoint | Descrição |
|---|---|---|
| GET | /api/pcs | Lista todos com status (RF04) |
| GET | /api/pcs/{id}/status | Status individual |

**Usuários**
| Método | Endpoint | Descrição |
|---|---|---|
| GET | /api/usuarios | Lista todos (RF24) |
| GET | /api/usuarios?nome={busca} | Busca por nome (RF25) |
| GET | /api/usuarios/{id} | Detalhe |
| POST | /api/usuarios | Cadastro |

**Financeiro**
| Método | Endpoint | Descrição |
|---|---|---|
| POST | /api/recargas | Adiciona saldo (RF27) |
| POST | /api/reembolsos | Estorna valor (RF28) |
| GET | /api/reembolsos | Lista reembolsos (RF29) |
| GET | /api/financeiro/receita-dia | Receita do dia (RF32) |

---

## 6. Ordem sugerida de implementação

Pensada pra você ver o projeto "andar" rápido, começando pelo que já está 100% fechado no doc de requisitos:

1. **Setup do projeto** — Spring Initializr (Web, JPA, PostgreSQL Driver, WebSocket, Validation), configurar `application.properties`/`.yml` com conexão do banco.
2. **Entidade PC + StatusPC** — a mais simples, sem dependências. CRUD básico + repository.
3. **WebSocketHandler** — endpoint `/ws/pc`, registrar conexão por `nome` (RF14, RF17), atualizar status pra OFFLINE na desconexão (RF03).
4. **Entidade Usuario** — sem dependências ainda de Sessao.
5. **Entidade Sessao + SessaoService** — aqui entram as regras de negócio principais (RN01–RN08) e o timer com `ScheduledFuture`. É a parte mais delicada, deixe pra quando as peças anteriores já estiverem testadas.
6. **Controllers REST** de PC e Sessão — expor o que já foi construído.
7. **Recarga e Reembolso** — dependem só de Usuario, podem entrar em paralelo com o passo 5 se quiser variar.
8. **Endpoints de histórico e receita do dia** — consultas agregadas, ficam mais fáceis com tudo populado.

Sugestão prática: implemente e teste cada passo com o Postman/Insomnia antes de passar pro próximo — isso dá a sensação de "projeto andando" que você mencionou, sem esperar tudo pronto pra ver resultado.

---

## 7. Pontos que valem uma decisão antes de codar

Esses não bloqueiam o começo, mas valem 5 minutos de decisão pra não precisar migrar banco depois:

- **Tarifa/hora**: campo fixo em `application.properties` por enquanto, ou tabela de configuração? (o doc original deixou em aberto)
- **Autenticação do operador**: mesmo que comece sem segurança real, definir se vai ser sessão HTTP ou JWT evita retrabalho no controller depois.
- **Operador como entidade**: hoje o campo `operador` em Recarga está como String simples — se for ter login de operador, melhor já ser uma FK.

---

*Documento vivo — atualize conforme o modelo evoluir durante a implementação.*
