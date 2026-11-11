# Lan House — Back-end

Servidor central do sistema de gerenciamento de lan house (Java 21 + Spring Boot 3).

## Status atual da implementação

Seguindo a ordem sugerida no documento de estrutura do back-end:

- [x] 1. Setup do projeto (Maven, dependências, configuração de banco)
- [x] 2. Entidade `PC` + enum `StatusPC` + repository
- [x] 3. `PcWebSocketHandler` — registra conexão dos agentes, atualiza status LIVRE/OFFLINE
- [x] Controller REST de leitura de PCs (`GET /api/pcs`, `GET /api/pcs/{id}/status`)
- [ ] 4. Entidade `Usuario`
- [ ] 5. Entidade `Sessao` + `SessaoService` (timer, regras RN01–RN08)
- [ ] 6. Controllers REST de Sessão
- [ ] 7. `Recarga` e `Reembolso`
- [ ] 8. Endpoints de histórico e receita do dia

## Pré-requisitos

- Java 21
- Maven 3.9+
- PostgreSQL rodando localmente (ou ajuste `src/main/resources/application.yml`)

## Banco de dados

Crie o banco antes de rodar a aplicação:

```sql
CREATE DATABASE lanhouse;
```

As tabelas são criadas automaticamente pelo Hibernate (`ddl-auto: update`) — não precisa criar manualmente.

## Rodando o projeto

```bash
mvn spring-boot:run
```

Este é o **Serviço Núcleo**: sobe em `http://localhost:8081` (porta interna). A entrada pública
continua sendo `http://localhost:8080`, servida pelo `lanhouse-gateway`, que encaminha `/api/**`
e `/ws/pc/**` para cá — por isso os exemplos abaixo com 8080 seguem valendo com o gateway no ar.
O CORS também fica no gateway.

O `application.yml` deste serviço é a fonte única da conexão com o banco: `lanhouse-relatorios`
e `lanhouse-notificacoes` o importam em vez de repetir as credenciais.

## Testando a conexão WebSocket do agente

Sem ter o agente pronto ainda, dá pra simular a conexão com qualquer cliente WebSocket
(ex: extensão do Postman, ou `wscat`):

```bash
wscat -c "ws://localhost:8080/ws/pc?nome=PC-01"
```

Depois de conectar, chame `GET http://localhost:8080/api/pcs` — o `PC-01` deve aparecer
com status `LIVRE`. Ao fechar a conexão do wscat, o status deve mudar para `OFFLINE`.

## Estrutura de pacotes

Ver `estrutura_backend_lanhouse.md` (documento de arquitetura) para a explicação completa
de cada pacote e o modelo de dados planejado.
