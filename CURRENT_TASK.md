# CURRENT_TASK.md — Estado atual do trabalho

## Etapa atual

**Código, testes automatizados, infraestrutura e documentação concluídos.**
A validação final com Docker (`docker compose up` após o último ajuste de UI e
`./mvnw verify` com o teste de fumaça) ficou pendente porque o Docker Desktop desta
máquina apresentou erros 500/503 do engine. O usuário informou que fará essa validação
manualmente.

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
- [x] **Etapa 7 — testes:** 37 testes de unidade/Testcontainers verdes; teste de fumaça
  com WildFly + WAR + PostgreSQL implementado, pendente de execução local por
  instabilidade do Docker Desktop (deve rodar no CI ou manualmente).
- [x] **Etapa 8 — infra:** Dockerfile multi-stage, `docker-compose.yml`,
  `.env.example`, `.dockerignore` e GitHub Actions.
- [x] **Etapa 9 — documentação:** README completo, Mermaid, quadro de escopos,
  "Lazy DataTable na prática", armadilhas, placeholders em `docs/img`, LICENSE MIT.
- [ ] **Etapa 10 — validação final:** repetir `docker compose up --build` após o ajuste
  final de colunas, rodar `./mvnw verify` em Docker saudável e confirmar CI verde.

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

## O que ficou pendente (validação manual)

1. `docker compose up --build` após o ajuste final de colunas do `p:dataTable` de
   clientes (a versão anterior subiu, criou o seed e foi testada no navegador).
2. `./mvnw verify` completo em Docker saudável. Os 37 testes JUnit/Testcontainers já
   passaram; falta o `SmokeIT` (WildFly + WAR + PostgreSQL) concluir.
3. Primeiro push para o GitHub e confirmação do badge verde do workflow `ci.yml`.
4. Opcional: substituir os placeholders SVG de `docs/img` por capturas PNG reais.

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
  com Docker do GitHub é o ambiente recomendado para o teste de fumaça.
- O pull da imagem do WildFly é grande (~700 MB); o primeiro `verify` pode demorar.
- A configuração do datasource no container é feita por CLI offline no entrypoint.
- A máscara dinâmica de CPF/CNPJ, o converter e o filtro customizado com
  `p:selectOneMenu` foram validados no navegador contra o PostgreSQL real.
- Não usar `@SessionScoped`/`@RequestScoped` em beans de tela.
