# CURRENT_TASK.md — Estado atual do trabalho

## Etapa atual

**Etapa 5 — camada web (lazy models, beans e páginas).** Em andamento.

## Checklist de etapas

- [x] **Etapa 1 — Passo Zero:** criar `AI_RULES.md`, `ARCHITECTURE.md`, `CONTEXT.md` e
  `CURRENT_TASK.md`; definir stack, versões verificadas e decisões.
- [x] **Etapa 2 — build:** Maven WAR, wrapper, `pom.xml`, dependências fixadas,
  `persistence.xml`, `beans.xml`, `web.xml`, `faces-config.xml`; build vazio.
- [x] **Etapa 3 — domínio:** entidades, enums, `Documento`, DTOs, formulário,
  Bean Validation, utilitários CPF/CNPJ, consultas e testes unitários. `mvn test` verde
  (7 testes).
- [x] **Etapa 4 — persistência:** repositórios, serviços, Flyway, seed dev; testes
  Testcontainers de filtro/ordenação/paginação/count. `mvn test` verde (30 testes).
- [ ] **Etapa 5 — web:** lazy models, beans `@ViewScoped`, converters/validators,
  páginas `clientes.xhtml` e `pedidos.xhtml`, diálogo, confirmação, AJAX.
- [ ] **Etapa 6 — acabamento:** layout responsivo, i18n, dashboard, páginas de erro,
  `ExceptionHandler`/`ViewExpiredException`.
- [ ] **Etapa 7 — testes finais:** serviço com Testcontainers e fumaça com WildFly.
- [ ] **Etapa 8 — infra:** Dockerfile multi-stage, `docker-compose.yml`, `.env.example`,
  GitHub Actions.
- [ ] **Etapa 9 — documentação final:** README completo, Mermaid, quadro de escopos,
  "Lazy DataTable na prática", placeholders em `docs/img`, LICENSE, `.gitignore`.
- [ ] **Etapa 10 — validação:** `docker compose up`, teste manual da UI, `./mvnw verify`,
  CI verde, push.

## Decisões já tomadas

- **Servidor:** WildFly 36.0.1.Final (EE 10, Java 21), imagem `-jdk21`, por trazer
  Hibernate ORM 6 nativo e ser a última linha standard EE 10.
- **PrimeFaces:** 16.0.3, artefato `org.primefaces:primefaces` **sem classifier**
  (a linha 16 removeu `javax` e tem baseline Jakarta Faces 4.0).
- **Java:** 21.
- **Banco:** PostgreSQL 18.7, imagem `postgres:18.7-alpine`.
- **Migração:** Flyway 13.13.0 + `flyway-database-postgresql`.
- **Testes:** JUnit 5.14.5, Testcontainers 1.21.4, Hibernate 6.6.59.Final (test scope).
- **Listagens:** clientes (CRUD completo) e pedidos (consulta) ambas lazy e projetadas.
- **Seed:** Java, `APP_SEED_ENABLED`, ~5.000 clientes + pedidos determinísticos.
- **Domínio:** fictício; nomes/e-mails/documentos sintéticos.

## Próximos passos imediatos

1. Criar `.mvn/wrapper`, `mvnw`, `mvnw.cmd`, `.gitattributes`, `.editorconfig`.
2. Criar `pom.xml` com versões verificadas e plugins.
3. Criar esqueletos de configuração (`persistence.xml`, `beans.xml`, `web.xml`,
   `faces-config.xml`) e validar `./mvnw -q -DskipTests package`.
4. Commit `chore: configura build Maven e estrutura Jakarta EE 10`.

## Comandos de validação

```bash
# Windows
.\mvnw.cmd -q -DskipTests package
.\mvnw.cmd verify

# Linux/macOS
./mvnw -q -DskipTests package
./mvnw verify

# Docker (após configurar .env)
docker compose up --build
```

## Riscos e atenções

- Testcontainers e o teste de fumaça exigem Docker rodando.
- O pull da imagem do WildFly é grande (~700 MB); o primeiro `verify` pode demorar.
- A configuração do datasource no container é feita por CLI offline no entrypoint.
- A máscara dinâmica de CPF/CNPJ e o converter precisam ser validados na UI.
- O filtro customizado com `p:selectOneMenu` deve enviar o valor via `PF('tbl').filter()`.
- Não usar `@SessionScoped`/`@RequestScoped` em beans de tela.
