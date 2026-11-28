# CURRENT_TASK.md — Estado atual do trabalho

## Etapa atual

**Concluído.** Código, testes, infraestrutura, CI e documentação entregues. O CI do
GitHub passou nos dois jobs (`Build, testes e fumaça` e `Build da imagem Docker`),
incluindo `./mvnw verify` com Testcontainers e o teste de fumaça com WildFly real.

O Docker Desktop da máquina local apresentou erros 500/503 em uma execução isolada; a
repetição local de `./mvnw verify` e do Compose fica como validação manual opcional.
O usuário informou que fará os testes restantes manualmente.

**Nesta rodada, a solicitação é apenas documentar o que falta; não tentar subir o Docker
nem executar testes.** O roteiro completo e as pendências estão em
`docs/TESTES_MANUAIS.md`.

## Checklist de etapas

- [x] **Etapa 1 — Passo Zero:** `AI_RULES.md`, `ARCHITECTURE.md`, `CONTEXT.md` e
  `CURRENT_TASK.md`; stack, versões verificadas e decisões.
- [x] **Etapa 2 — build:** Maven WAR, wrapper 3.3.4 / Maven 3.9.16, dependências
  fixadas, `persistence.xml`, `beans.xml`, `web.xml`, `faces-config.xml`.
- [x] **Etapa 3 — domínio:** entidades, enums, `Documento`, DTOs, formulário, Bean
  Validation, utilitários CPF/CNPJ, consultas e testes unitários.
- [x] **Etapa 4 — persistência:** repositórios, serviços, Flyway, seed dev; testes
  Testcontainers de filtro, ordenação, paginação e count. `mvn test` verde.
- [x] **Etapa 5 — web:** lazy models, beans `@ViewScoped`, converter/validator,
  `clientes.xhtml`, `pedidos.xhtml`, diálogo, confirmação e AJAX. CRUD validado no
  navegador (criar, filtrar, editar, excluir com confirmação).
- [x] **Etapa 6 — acabamento:** layout responsivo, i18n, dashboard, páginas de erro,
  `ExceptionHandler` e `ViewExpiredException`.
- [x] **Etapa 7 — testes:** 37 testes de unidade/Testcontainers verdes; `SmokeIT` com
  WildFly + WAR + PostgreSQL passou no CI.
- [x] **Etapa 8 — infra:** Dockerfile multi-stage, `docker-compose.yml`,
  `.env.example`, `.dockerignore` e GitHub Actions. Build da imagem Docker verde no CI.
- [x] **Etapa 9 — documentação:** README completo, Mermaid, quadro de escopos,
  "Lazy DataTable na prática", armadilhas, placeholders em `docs/img`, LICENSE MIT.
- [x] **Etapa 10 — validação:** CI verde nos dois jobs; push em `main` concluído.
  Validação local do Compose/`verify` fica opcional por instabilidade do Docker Desktop.

## Decisões já tomadas

- **Servidor:** WildFly 36.0.1.Final (EE 10, Java 21), imagem `-jdk21`, por trazer
  Hibernate ORM 6 nativo e ser a última linha standard EE 10.
- **PrimeFaces:** 16.0.3, artefato `org.primefaces:primefaces` **sem classifier**
  (a linha 16 removeu `javax` e tem baseline Jakarta Faces 4.0). Tema `saga-blue`.
- **Java:** 21.
- **Banco:** PostgreSQL 18.7, imagem `postgres:18.7-alpine`.
- **Migração:** Flyway 13.13.0 + `flyway-database-postgresql`.
- **Testes:** JUnit 5.14.5, Testcontainers 1.21.4, Hibernate 6.6.59.Final (test scope),
  Yasson 3.0.5 (formatador JSON-B do Hibernate em teste).
- **Listagens:** clientes (CRUD completo) e pedidos (consulta), ambas lazy e projetadas.
- **Seed:** Java, `APP_SEED_ENABLED`, 5.000 clientes e 7.500 pedidos determinísticos.
- **Domínio:** fictício; nomes/e-mails/documentos sintéticos.

## Pendências opcionais

O roteiro completo, com status, passos e prioridades, está em `docs/TESTES_MANUAIS.md`.
Nesta rodada **não** houve execução manual: o Docker Desktop está indisponível e a
solicitação atual é apenas registrar o que falta.

1. Repetir `docker compose up --build` localmente em um Docker Desktop saudável e
   confirmar o layout final da tabela de clientes.
2. Repetir `./mvnw verify` localmente, se desejar; o mesmo comando já passou no CI.
3. Executar os casos manuais marcados como **PENDENTE** no roteiro (validações de
   formulário, CNPJ, filtros de pedidos, multi-sort, páginas de erro e responsividade).
4. Substituir os placeholders SVG de `docs/img` por capturas PNG reais.
5. Adicionar autenticação/autorização antes de qualquer uso em produção (fora do escopo).

## Comandos de validação

```bash
# Windows
.\mvnw.cmd -DskipTests package
.\mvnw.cmd verify

# Linux/macOS
./mvnw -DskipTests package
./mvnw verify

# Docker (após configurar .env)
docker compose up --build
```

## Riscos e atenções

- O Docker Desktop local apresentou instabilidade de engine (500/503) sob carga; o CI
  com Docker do GitHub executou o teste de fumaça e o build da imagem com sucesso.
- O pull da imagem do WildFly é grande (~700 MB); o primeiro `verify` pode demorar.
- A configuração do datasource no container é feita por CLI offline no entrypoint.
- A máscara dinâmica de CPF/CNPJ, o converter e o filtro customizado com
  `p:selectOneMenu` foram validados no navegador contra o PostgreSQL real.
- Não usar `@SessionScoped`/`@RequestScoped` em beans de tela.
