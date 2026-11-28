# ARCHITECTURE.md — Arquitetura do jsf-primefaces-jakarta

## 1. Visão geral

Aplicação web monolítica empacotada como WAR, executada no WildFly 36 (Jakarta EE 10,
Java 21). A UI é renderizada no servidor com Jakarta Faces 4.0 + PrimeFaces 16.0.3.
A persistência usa Jakarta Persistence 3.1 com Hibernate ORM 6 fornecido pelo servidor
e PostgreSQL. As migrações são aplicadas por Flyway na subida da aplicação.

O objetivo arquitetural principal é mostrar uma listagem lazy "de verdade": paginação,
ordenação multi-coluna e filtros por coluna traduzidos para Criteria API, com count
separado e projeção para DTO. Nenhuma lista completa é carregada em memória e nenhuma
entidade com associação é enviada para a view.

## 2. Camadas

```mermaid
flowchart TD
    V["view<br/>XHTML + Facelets + PrimeFaces"] --> B["bean<br/>@Named @ViewScoped"]
    B --> L["LazyDataModel<br/>load(first, pageSize, sortBy, filterBy)"]
    L --> S["service<br/>@ApplicationScoped @Transactional"]
    S --> R["repository<br/>EntityManager + Criteria API"]
    R --> Q["query<br/>ClienteConsulta / PedidoConsulta"]
    R --> E["entity<br/>JPA, associações LAZY"]
    R --> D["DTO<br/>projeção de leitura / formulário"]
    S --> V
    C["config<br/>Flyway @Startup + seed dev"] --> S
    C --> R
```

### Pacotes

```
br.com.exemplo.crud
├── config          # Flyway, seed de desenvolvimento
├── dto             # ClienteDTO, PedidoDTO, ClienteForm
├── entity          # Cliente, Pedido, Documento, enums
├── query           # FiltroCliente, Ordenacao, consultas Criteria
├── repository      # ClienteRepository, PedidoRepository
├── service         # ClienteService, PedidoService, regra de negócio
├── util            # CPF/CNPJ, formatação
├── validation      # constraint Bean Validation de documento
└── web
    ├── bean        # ClienteBean, PedidoBean, DashboardBean (@ViewScoped)
    ├── converter   # DocumentoConverter
    ├── exception   # ExceptionHandler / Factory
    ├── lazy        # ClienteLazyDataModel, PedidoLazyDataModel
    └── validator   # DocumentoValidator (JSF)
```

## 3. Modelo de domínio

```mermaid
erDiagram
    CLIENTE ||--o{ PEDIDO : "possui"
    CLIENTE {
        bigint id PK
        varchar nome
        varchar tipo_pessoa
        varchar documento UK
        varchar email
        varchar telefone
        varchar cidade
        char uf
        date data_cadastro
        boolean ativo
        bigint version
    }
    PEDIDO {
        bigint id PK
        varchar numero UK
        bigint cliente_id FK
        date data_pedido
        numeric valor_total
        varchar status
        bigint version
    }
```

- `Cliente` possui `@OneToMany(mappedBy = "cliente", fetch = LAZY)` para `Pedido`, mas
  a coleção **não é usada em telas**.
- `Pedido` possui `@ManyToOne(fetch = LAZY)` para `Cliente`. A listagem de pedidos usa
  `JOIN` + projeção para `PedidoDTO`, sem inicializar a entidade.
- `Documento` é um `@Embeddable` com o valor numérico (somente dígitos) e formatação
  CPF/CNPJ. O tipo (`FISICA`/`JURIDICA`) fica em `Cliente`.
- `@Version` em `Cliente` e `Pedido` protege contra atualizações concorrentes.

## 4. Fluxo do `p:dataTable` lazy

```mermaid
sequenceDiagram
    autonumber
    participant U as Usuário
    participant PF as PrimeFaces dataTable
    participant LM as ClienteLazyDataModel
    participant S as ClienteService
    participant R as ClienteRepository
    participant Q as ClienteConsulta
    participant DB as PostgreSQL

    U->>PF: pagina / ordena / filtra
    PF->>LM: load(first, pageSize, sortBy, filterBy)
    LM->>LM: traduz FilterMeta/SortMeta<br/>(allowlist de campos)
    LM->>S: paginar(filtro, first, pageSize, ordenacoes)
    S->>R: paginar(...)
    R->>Q: predicados + ordenação (Criteria)
    R->>DB: SELECT count(*) com filtros
    DB-->>R: total
    R->>DB: SELECT colunas -> DTO<br/>ORDER BY ... LIMIT/OFFSET
    DB-->>R: página de DTOs
    R-->>S: ResultadoPagina(itens, total)
    S-->>LM: ResultadoPagina
    LM->>PF: setRowCount(total) + itens
    PF-->>U: tabela renderizada
```

### Regras da consulta

1. `FiltroCliente` contém apenas campos de filtro conhecidos.
2. `ClienteConsulta.predicados(...)` monta `LIKE`/`equals` com `lower`, `trim` e
   normalização de documento/UF.
3. O count usa a **mesma** lista de predicados.
4. A listagem seleciona colunas e usa `cb.construct(ClienteDTO.class, ...)`.
5. A ordenação usa allowlist (`nome`, `documento`, `tipoPessoa`, `email`, `cidade`,
   `uf`, `dataCadastro`, `ativo`), com `id` como desempate.
6. `first` é normalizado para `>= 0`; `pageSize` é limitado a 100.
7. `PedidoConsulta` faz `JOIN` em `cliente` para filtrar/ordenar/projetar
   `clienteNome` em uma única consulta.

## 5. Escopos e transações

| Componente | Escopo | Motivo |
|---|---|---|
| `ClienteBean`, `PedidoBean`, `DashboardBean` | `@ViewScoped` | Estado do formulário, diálogo, lazy model e filtros sobrevivem ao AJAX da mesma view. |
| `ClienteService`, `PedidoService` | `@ApplicationScoped` + `@Transactional` | Sem estado de tela; transação declarativa. |
| `ClienteRepository`, `PedidoRepository` | `@ApplicationScoped` | `EntityManager` é proxy thread-safe; sem estado mutável. |
| `DocumentoConverter`, `DocumentoValidator` | JSF managed | Criados pelo Faces; sem estado. |
| `DatabaseMigrator` | EJB `@Singleton` + `@Startup` | Executa uma vez na subida. |
| `DevSeedService` | `@ApplicationScoped` + `@Transactional` | Seed em transação única, chamado pelo migrator. |

Não há `@RequestScoped` em tela nem `@SessionScoped`. O README explica os erros comuns.

## 6. Persistência e migrações

- `persistence.xml` declara a unidade `appPU` com datasource JTA
  `java:jboss/datasources/CrudDemoDS`.
- `V1__schema.sql` cria tabelas, sequências, FKs, unique constraints e índices.
- `DatabaseMigrator` (EJB `@Startup`) executa `Flyway.migrate()` no `@PostConstruct`.
- Em desenvolvimento (`APP_SEED_ENABLED=true`), `DevSeedService` cria ~5.000 clientes e
  pedidos determinísticos, em lotes, se a tabela estiver vazia.
- O seed usa `for` explícito e comentários inline, conforme `AI_RULES.md`.
- O usuário de banco da aplicação é o mesmo do schema na demonstração; em produção,
  separar usuário de migração e de runtime.

## 7. Tratamento de erros

- `AppExceptionHandlerFactory` registra `AppExceptionHandler` no `faces-config.xml`.
- `ViewExpiredException`: remove o evento, adiciona mensagem flash e redireciona para
  `/erro/expirada.xhtml`.
- Exceções inesperadas: logadas com `java.util.logging` e tratadas pela página
  `/erro/erro.xhtml` (`web.xml`).
- `RegraNegocioException`: capturada no bean, convertida em `FacesMessage` e exibida no
  `p:growl`/`p:messages`. O diálogo permanece aberto para correção.
- Bean Validation e validadores JSF exibem mensagens no formulário, sem stack trace.

## 8. Internacionalização e layout

- `faces-config.xml` define locale padrão `pt_BR` e o bundle `messages` (variável
  `msg` no EL).
- `ValidationMessages_pt_BR.properties` traduz as mensagens de Bean Validation.
- Template `WEB-INF/templates/layout.xhtml` com `ui:composition`, cabeçalho, navegação,
  conteúdo e rodapé.
- CSS próprio em `resources/css/app.css`, com grid responsivo e breakpoints simples.
- PrimeFaces usa o tema padrão `saga`; não há dependência de tema externo.

## 9. Build, execução e CI

- Maven WAR (`jsf-primefaces-jakarta.war`), Java 21, wrapper Maven 3.3.4 / Maven 3.9.16.
- `Dockerfile` multi-stage:
  1. `maven:3.9.11-eclipse-temurin-21` compila o WAR;
  2. `quay.io/wildfly/wildfly:36.0.1.Final-jdk21` recebe o WAR, o driver PostgreSQL
     como módulo JBoss e um entrypoint que configura o datasource por variáveis de
     ambiente.
- `docker-compose.yml`: PostgreSQL 18.7 com healthcheck + app com healthcheck via
  `jboss-cli`.
- GitHub Actions: job de build/testes (`./mvnw verify`, com Docker para Testcontainers)
  e job de build da imagem Docker.
- Testcontainers:
  - repositório/serviço com PostgreSQL real;
  - consultas cobrindo filtro, ordenação, paginação e count;
  - fumaça com WildFly + WAR + PostgreSQL e GET em `/` e `/clientes.xhtml`.

## 10. Decisões e trade-offs

| Decisão | Alternativa descartada | Motivo |
|---|---|---|
| DTO/projeção | Entidade + `LEFT JOIN FETCH` | Evita N+1, serialização de entidade e surpresa de lazy. |
| Criteria API | SQL concatenado | Type-safe, allowlist e portabilidade. |
| Count separado | `size()` da lista | Correção e performance; não carrega tudo. |
| WildFly 36 | Payara 6 / WildFly 42 | EE 10 + Hibernate 6 nativo; WildFly 42 é EE 11. |
| PrimeFaces 16.0.3 sem classifier | PrimeFaces 15 com classifier `jakarta` | PF 16 é a linha atual com baseline Faces 4.0 e removeu o legado `javax`. |
| Flyway na subida | `hbm2ddl.auto=update` | Schema versionado e reproduzível. |
| Sem Open Session in View | OSIV | Força a view a usar DTO; falha cedo se alguém tentar lazy fora da transação. |

## 11. Estrutura de diretórios

```
.
├── .github/workflows/ci.yml
├── .mvn/wrapper/
├── docs/img/                  # placeholders das capturas
├── src/main/java/br/com/exemplo/crud/...
├── src/main/resources/
│   ├── META-INF/persistence.xml
│   ├── db/migration/V1__schema.sql
│   ├── messages.properties
│   └── ValidationMessages_pt_BR.properties
├── src/main/webapp/
│   ├── WEB-INF/templates/layout.xhtml
│   ├── WEB-INF/faces-config.xml
│   ├── WEB-INF/web.xml
│   ├── index.xhtml
│   ├── clientes.xhtml
│   ├── pedidos.xhtml
│   └── erro/
├── src/test/java/...
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
├── AI_RULES.md
├── ARCHITECTURE.md
├── CONTEXT.md
└── CURRENT_TASK.md
```
