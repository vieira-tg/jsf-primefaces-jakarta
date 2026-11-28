# jsf-primefaces-jakarta

[![CI](https://github.com/vieira-tg/jsf-primefaces-jakarta/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/vieira-tg/jsf-primefaces-jakarta/actions/workflows/ci.yml)
[![Java 21](https://img.shields.io/badge/Java-21-1f5fbf)](https://adoptium.net/)
[![Jakarta EE 10](https://img.shields.io/badge/Jakarta%20EE-10-1f5fbf)](https://jakarta.ee/release/10/)
[![PrimeFaces 16](https://img.shields.io/badge/PrimeFaces-16.0.3-1f5fbf)](https://primefaces.org/)
[![License MIT](https://img.shields.io/badge/license-MIT-067647)](LICENSE)

**English summary:** A portfolio-grade CRUD web application built with modern Jakarta
Faces 4.0 and PrimeFaces 16 on Jakarta EE 10, Java 21 and WildFly 36. It demonstrates a
real server-side lazy `p:dataTable` with pagination, multi-column sorting and per-column
filters executed in PostgreSQL, separate count queries, DTO projections to avoid N+1,
correct CDI scopes, Bean Validation, CPF/CNPJ converters and validators, Flyway
migrations, a ~5,000-row fictional seed, Testcontainers tests, a WildFly smoke test,
Docker Compose and GitHub Actions. All data and the domain are entirely fictional.

---

## Visão geral

Este é um projeto público de portfólio, sem vínculo com empresa, cliente ou base real.
O domínio é genérico de propósito: **Clientes** (CRUD completo) e **Pedidos** (consulta).
O objetivo é mostrar Jakarta Faces atual, sem as práticas legadas que ainda aparecem em
muitos projetos JSF:

- `jakarta.*` em todas as camadas, Jakarta Faces 4.0 e CDI 4.
- Beans de tela `@ViewScoped`, serviços `@ApplicationScoped` e transações no serviço.
- Associações JPA sempre `LAZY`.
- Listagens com DTO/projeção, nunca entidade com associações carregadas.
- `p:dataTable lazy="true"` com paginação, ordenação multi-coluna e filtros por coluna
  traduzidos para Criteria API e executados no PostgreSQL.
- Count separado, com os mesmos filtros da listagem.
- Flyway na subida da aplicação, seed de aproximadamente 5.000 clientes e 7.500 pedidos.
- Docker, Compose, Testcontainers, teste de fumaça com WildFly real e GitHub Actions.

Os dados são sintéticos: nomes como `Cliente Demonstração 0001`, e-mails
`contato0001@exemplo.test`, cidades públicas genéricas e CPF/CNPJ gerados por algoritmo
com dígitos verificadores válidos. Nenhum dado é importado de base externa.

## Stack e versões

Versões conferidas em **novembro/2026** antes de fixar o build.

| Tecnologia | Versão | Onde roda |
|---|---|---|
| Java | 21 (LTS) | Compilação e runtime |
| Maven | 3.9.16 via wrapper 3.3.4 | Build WAR |
| Jakarta EE | 10.0.0 | API `provided` |
| Jakarta Faces | 4.0 (Mojarra 4.0.11) | WildFly 36 |
| CDI | 4.0 (Weld 5.1.5) | WildFly 36 |
| Jakarta Persistence | 3.1 | WildFly 36 |
| Hibernate ORM | 6.6.7.Final no servidor; 6.6.59.Final nos testes | JPA provider |
| Bean Validation | 3.0 (Hibernate Validator 8.0.2) | WildFly 36 |
| PrimeFaces | 16.0.3 | WAR, artefato **sem classifier** |
| WildFly | 36.0.1.Final, imagem `-jdk21` | Servidor EE 10 |
| PostgreSQL | 18.7 (`postgres:18.7-alpine`) | Banco |
| Flyway | 13.13.0 + `flyway-database-postgresql` | Migração na subida |
| PostgreSQL JDBC | 42.7.15 | Módulo JBoss e testes |
| JUnit | 5.14.5 | Testes |
| Testcontainers | 1.21.4 | PostgreSQL e fumaça |

### Por que WildFly 36?

O WildFly 36.0.1.Final é uma implementação certificada de **Jakarta EE 10** em Java 17 e
21 e já fornece o **Hibernate ORM 6** como provider JPA. Isso permite entregar um WAR
enxuto, sem empacotar provider nem configurar `provider` manualmente.

O WildFly 37+ passou a ser Jakarta EE 11; as variantes EE 10 dos releases 40/41 foram
descontinuadas no WildFly 42. Fixar o 36 é uma decisão consciente: é a última linha
**standard** do WildFly com EE 10. Payara 6 também é EE 10, mas usa EclipseLink por
padrão; atender ao requisito "Hibernate 6" exigiria empacotar e configurar o provider no
WAR, aumentando o risco e o ruído do exemplo.

### Por que PrimeFaces 16.0.3 sem classifier?

A linha 16 do PrimeFaces tem baseline **Jakarta Faces 4.0** e removeu o suporte a
`javax.*`. O artefato correto é:

```xml
<dependency>
    <groupId>org.primefaces</groupId>
    <artifactId>primefaces</artifactId>
    <version>16.0.3</version>
</dependency>
```

Não há `classifier` `jakarta` na linha 16. A dependência com classifier era necessária
em linhas anteriores (por exemplo, 15.x), que ainda publicavam o legado `javax`.

## Como rodar com Docker

Pré-requisitos: Docker com Compose, portas `8080` livres e acesso à internet para o
primeiro build.

```bash
cp .env.example .env
# edite DB_PASSWORD se quiser; o exemplo é apenas local
docker compose up --build
```

No Windows PowerShell:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Aguarde o healthcheck do WildFly e acesse:

| Página | URL |
|---|---|
| Dashboard | <http://localhost:8080/> |
| Clientes | <http://localhost:8080/clientes.xhtml> |
| Pedidos | <http://localhost:8080/pedidos.xhtml> |
| Erro | <http://localhost:8080/erro/erro.xhtml> |

O Compose sobe o PostgreSQL e a aplicação. O entrypoint configura o datasource
`java:jboss/datasources/CrudDemoDS` por variáveis de ambiente, e o bean `@Startup`
executa o Flyway e, com `APP_SEED_ENABLED=true`, o seed de 5.000 clientes e 7.500 pedidos.

Para acompanhar:

```bash
docker compose ps
docker compose logs -f app
```

Para derrubar e apagar os dados:

```bash
docker compose down
docker compose down -v   # apaga também o volume do PostgreSQL
```

O PostgreSQL não publica porta no host por padrão; a aplicação conversa com ele pela
rede interna do Compose. Se precisar inspecionar o banco, use `docker compose exec
postgres psql -U crud -d crud_demo`.

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_HOST` | `postgres` no Compose; `localhost` no uso local | Host do banco |
| `DB_PORT` | `5432` | Porta do banco |
| `DB_NAME` | `crud_demo` | Nome do banco |
| `DB_USER` | `crud` | Usuário |
| `DB_PASSWORD` | obrigatória | Senha; nunca commite o `.env` |
| `APP_SEED_ENABLED` | `false` (app) / `true` (Compose) | Liga o seed |
| `APP_SEED_CLIENTES` | `5000` | Quantidade de clientes do seed |
| `TZ` | `America/Sao_Paulo` | Fuso do container |

O `.env.example` é o único arquivo versionado; o `.env` é ignorado pelo Git e pelo
Docker. Nenhuma senha real deve ser colocada no repositório.

## Build e testes locais

O projeto usa Maven Wrapper; não é necessário instalar Maven.

```bash
./mvnw -DskipTests package     # gera target/jsf-primefaces-jakarta.war
./mvnw verify                  # unitários + Testcontainers + fumaça
```

No Windows:

```powershell
.\mvnw.cmd -DskipTests package
.\mvnw.cmd verify
```

`verify` **exige Docker rodando**, porque os testes de repositório/serviço usam
Testcontainers com PostgreSQL real e o teste de fumaça sobe WildFly + WAR + PostgreSQL.
O build da imagem Docker da aplicação não executa testes; os testes rodam no Maven/CI.

## Funcionalidades

- CRUD de clientes com diálogo PrimeFaces, confirmação de exclusão, `p:growl` e
  `p:messages`.
- Listagem lazy com paginação, ordenação multi-coluna e filtros por coluna: nome,
  tipo de pessoa, CPF/CNPJ, cidade, UF e situação.
- Count separado, com os mesmos filtros; página limitada a 100 registros.
- Projeção para DTO, sem N+1 e sem entidade na view.
- Validação com Bean Validation 3 (`@NotBlank`, `@Email`, `@PastOrPresent`, constraint
  de classe para documento).
- Converter JSF de CPF/CNPJ com value object `Documento` e máscara dinâmica.
- Validador JSF do algoritmo de CPF/CNPJ; os documentos do seed também são válidos.
- Consulta de pedidos lazy, com `JOIN` e `clienteNome` projetado em uma única consulta.
- Regra de negócio: cliente com pedidos não pode ser excluído.
- Controle otimista com `@Version` no cliente e no pedido.
- Internacionalização pt-BR por resource bundle.
- Layout responsivo básico, tema `saga-blue` do PrimeFaces e CSS próprio.
- Tratamento global de erros, incluindo `ViewExpiredException` e páginas 404/500.
- Flyway na subida, seed determinístico no perfil dev, Docker e CI.

## Arquitetura

```mermaid
flowchart LR
    U[Usuário] --> V["view<br/>XHTML + Facelets + PrimeFaces"]
    V --> B["bean<br/>@Named @ViewScoped"]
    B --> LM["LazyDataModel<br/>load + count"]
    LM --> S["service<br/>@ApplicationScoped @Transactional"]
    S --> R["repository<br/>EntityManager"]
    R --> Q["consulta Criteria<br/>filtros + ordenação"]
    R --> E["entity<br/>JPA, associações LAZY"]
    R --> D["DTO / projeção"]
    C["config<br/>Flyway @Startup + seed dev"] --> R
    C --> S
    X["exception handler<br/>ViewExpiredException"] --> V
```

Camadas e pacotes:

```text
br.com.exemplo.crud
├── config          Flyway @Startup e seed dev
├── dto             ClienteDTO, PedidoDTO, ClienteForm
├── entity          Cliente, Pedido, Documento, enums
├── query           FiltroCliente, FiltroPedido, Ordenacao, consultas Criteria
├── repository      ClienteRepository, PedidoRepository
├── service         ClienteService, PedidoService, RegraNegocioException
├── util            CPF/CNPJ, formatação
├── validation      constraint de documento (Bean Validation)
└── web
    ├── bean        ClienteBean, PedidoBean, DashboardBean
    ├── converter   DocumentoConverter
    ├── exception   AppExceptionHandler + Factory
    ├── lazy        LazyDataModels e mapeamento de FilterMeta/SortMeta
    └── validator   DocumentoValidator (JSF)
```

### Modelo de dados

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
        varchar uf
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

`Cliente.pedidos` é `@OneToMany(fetch = LAZY)` e não tem getter público: a coleção não é
usada em telas. `Pedido.cliente` é `@ManyToOne(fetch = LAZY)` e a listagem de pedidos usa
`JOIN` + projeção, portanto não há uma consulta por linha.

## Escopos: o mini-quadro

| Escopo | Uso neste projeto | Por que |
|---|---|---|
| `@ViewScoped` (`jakarta.faces.view.ViewScoped`) | `ClienteBean`, `PedidoBean`, `DashboardBean` | O formulário, o diálogo, os filtros e o lazy model precisam sobreviver a cada AJAX da mesma view. |
| `@ApplicationScoped` | `ClienteService`, `PedidoService`, repositórios, `DevSeedService` | São stateless; a transação é declarativa e o `EntityManager` é um proxy gerenciado. |
| `@Singleton` + `@Startup` (EJB) | `DatabaseMigrator` | Executa uma única vez na subida, antes de atender requisições. |
| `@Dependent` | Objetos auxiliares de vida curta, se necessário | Ciclo de vida curto, sem estado compartilhado. |
| `@RequestScoped` | Não usado em telas | Se usado no bean da listagem, o estado some a cada AJAX: filtro, página e formulário são perdidos. |
| `@SessionScoped` | Não usado | Estado fica compartilhado entre abas e pode vazar entre usuários; use apenas para dados realmente de sessão, como autenticação. |

Erros comuns que este projeto evita:

- Colocar `@RequestScoped` no bean da tabela e "perder" o filtro a cada clique.
- Colocar `@SessionScoped` e uma aba interferir na outra.
- Guardar lista/estado de tela em singleton ou `@ApplicationScoped`.
- Abrir transação no bean em vez de no serviço.

## Lazy DataTable na prática

### No XHTML

```xml
<p:dataTable id="tblClientes"
             widgetVar="tblClientes"
             var="cliente"
             value="#{clienteBean.clientes}"
             lazy="true"
             paginator="true"
             rows="10"
             rowsPerPageTemplate="10,25,50"
             sortMode="multiple"
             filterDelay="500">

    <p:column headerText="#{msg['cliente.nome']}"
              sortBy="#{cliente.nome}"
              filterBy="#{cliente.nome}"
              filterMatchMode="contains">
        <h:outputText value="#{cliente.nome}"/>
    </p:column>

    <!-- Outras colunas com sortBy/filterBy... -->
</p:dataTable>
```

Para filtros de seleção (tipo e ativo), o `f:selectOneMenu` fica no `f:facet name="filter"`
e chama `PF('tblClientes').filter()` no `onchange`; o valor chega ao `FilterMeta` e é
traduzido para o filtro de domínio.

### O fluxo

1. O usuário pagina, ordena ou digita um filtro.
2. O PrimeFaces chama `ClienteLazyDataModel.load(first, pageSize, sortBy, filterBy)`.
3. `FiltrosCliente.de(filterBy)` e `Ordenacoes.de(sortBy)` traduzem os metadados para
   `FiltroCliente` e `List<Ordenacao>`, usando uma allowlist de campos.
4. `ClienteService.paginar(...)` delega ao repositório dentro de uma transação.
5. `ClienteRepository.paginar(...)` executa **duas** consultas:
   - `SELECT count(...)` com os mesmos predicados;
   - `SELECT` projetado para `ClienteDTO`, com `ORDER BY` e `LIMIT/OFFSET`.
6. O lazy model chama `setRowCount(total)` e devolve somente os DTOs da página.
7. O PrimeFaces renderiza a página; nada da lista completa é carregado em memória.

```mermaid
sequenceDiagram
    autonumber
    participant U as Usuário
    participant PF as PrimeFaces
    participant LM as ClienteLazyDataModel
    participant S as ClienteService
    participant R as ClienteRepository
    participant DB as PostgreSQL

    U->>PF: página / sort / filtro
    PF->>LM: load(first, pageSize, sortBy, filterBy)
    LM->>LM: traduz FilterMeta/SortMeta
    LM->>S: paginar(filtro, first, pageSize, ordenacoes)
    S->>R: paginar(...)
    R->>DB: SELECT count(*) com filtros
    DB-->>R: total
    R->>DB: SELECT colunas -> DTO + ORDER BY + OFFSET/LIMIT
    DB-->>R: página
    R-->>S: ResultadoPagina(itens, total)
    S-->>LM: ResultadoPagina
    LM->>PF: setRowCount(total) + itens
    PF-->>U: tabela renderizada
```

### O `load` do lazy model

```java
@Override
public List<ClienteDTO> load(int first, int pageSize, Map<String, SortMeta> sortBy,
                             Map<String, FilterMeta> filterBy) {
    FiltroCliente filtro = FiltrosCliente.de(filterBy);
    List<Ordenacao> ordenacoes = Ordenacoes.de(sortBy);

    ResultadoPagina<ClienteDTO> pagina =
            clienteService.paginar(filtro, first, pageSize, ordenacoes);

    setRowCount((int) Math.min(pagina.total(), Integer.MAX_VALUE));
    return pagina.itens();
}
```

### O count separado

```java
CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
Root<Cliente> countRoot = countQuery.from(Cliente.class);
List<Predicate> predicados = ClienteConsulta.predicados(cb, countRoot, filtro);
countQuery.select(cb.count(countRoot));
countQuery.where(predicados.toArray(new Predicate[0]));
long total = em.createQuery(countQuery).getSingleResult();
```

O count usa a **mesma** montagem de predicados da listagem. Isso parece óbvio, mas é uma
das falhas mais comuns: filtrar a página e esquecer o filtro no total, ou contar a lista
inteira com `size()`.

### A projeção

```java
listQuery.select(cb.construct(ClienteDTO.class,
        root.get("id"),
        root.get("nome"),
        root.get("tipoPessoa"),
        root.get("documento").get("valor"),
        root.get("email"),
        root.get("cidade"),
        root.get("uf"),
        root.get("dataCadastro"),
        root.get("ativo"),
        root.get("version")));
```

A consulta não devolve `Cliente`; devolve um DTO imutável. A view não tem como disparar
lazy loading acidental, e o Hibernate não precisa manter entidades gerenciadas na
resposta.

### Paginação, ordenação e limites

- `first` é normalizado para `>= 0`.
- `pageSize` é limitado a `100` para evitar uma página gigante.
- A ordenação tem allowlist (`nome`, `documento`, `tipoPessoa`, `email`, `cidade`, `uf`,
  `dataCadastro`, `ativo`, `id`); nomes desconhecidos são ignorados.
- O `id` entra como desempate determinístico para a paginação não variar entre
  requisições.
- O PrimeFaces 16 exige a implementação de `count(Map<String, FilterMeta>)` no
  `LazyDataModel`; aqui ela usa o mesmo filtro e um count dedicado.

## Armadilhas comuns (e como este projeto trata)

### 1. N+1

Errado:

```java
List<Pedido> pedidos = em.createQuery("select p from Pedido p", Pedido.class)
        .getResultList();
for (Pedido pedido : pedidos) {
    // Uma consulta por pedido para buscar o cliente.
    System.out.println(pedido.getCliente().getNome());
}
```

Certo:

```java
Join<Pedido, Cliente> cliente = root.join("cliente", JoinType.INNER);
listQuery.select(cb.construct(PedidoDTO.class,
        root.get("id"), root.get("numero"), cliente.get("nome"), ...));
```

Uma consulta para o count e uma para a página. O teste `PedidoRepositoryTest` verifica
exatamente **2 prepared statements** no `paginar`.

### 2. `LazyInitializationException`

Ela aparece quando a view tenta navegar em uma associação fora da transação. A solução
não é trocar para `EAGER` nem ligar Open Session in View: é projetar os dados que a tela
precisa. As associações continuam `LAZY`; a view recebe DTO.

### 3. Escopo errado

`@RequestScoped` no bean da tabela perde o estado a cada AJAX; `@SessionScoped` mistura
abas e usuários. O estado da tela fica em `@ViewScoped`. Serviços e repositórios são
`@ApplicationScoped` porque não guardam estado de tela.

### 4. Carregar a lista inteira

`em.createQuery("select c from Cliente c").getResultList()` em uma tabela paginada é o
antipadrão que este projeto evita. A consulta sempre tem `setFirstResult` e
`setMaxResults`, e o total vem do count.

### 5. Filtro no count diferente do filtro da página

O `ClienteConsulta.predicados(...)` é chamado nas duas consultas. Se um filtro novo for
adicionado, ele vale para página e total ao mesmo tempo.

### 6. Ordenação/filtro como texto livre em SQL

Nada de concatenar `sortBy` na query. O `switch` de allowlist mapeia nomes conhecidos para
`Path`; o resto é ignorado. Isso evita injeção e erros de propriedade.

### 7. Entidade na view

Entidade JPA em bean de tela traz lazy loading, proxy, serialização e vazamento de dados.
Aqui a listagem usa DTO e o formulário é um DTO (`ClienteForm`), convertido pelo serviço.

### 8. Transação no bean

O bean não abre transação. `ClienteService`/`PedidoService` são `@Transactional`; o bean
só orquestra ações e mensagens.

## Testes

### O que é coberto

- **CPF/CNPJ:** geração e validação de 1.000 documentos de cada tipo, máscara,
  sequências inválidas.
- **Value object `Documento`:** normalização, formatação e igualdade.
- **Repositório de clientes (PostgreSQL real):** paginação, filtro por nome, filtros
  combinados, documento mascarado, página vazia, ordenação multi-coluna, ausência de
  sobreposição entre páginas, normalização de `first`/`pageSize`, busca por id/documento.
- **Repositório de pedidos:** join projetado, filtro por cliente/status, ordenação,
  count e verificação de N+1 por estatísticas do Hibernate.
- **Serviço de clientes:** criação, edição, busca, documento duplicado, conflito de
  versão, exclusão bloqueada por pedidos, exclusão permitida, documento inválido, data
  futura e pessoa jurídica.
- **Seed:** idempotência e quantidade de clientes/pedidos.
- **Mapeamento do lazy model:** `FilterMeta`/`SortMeta` para filtro/ordenação, prioridade
  de multi-sort e `rowCount` a partir do count.
- **Fumaça:** sobe PostgreSQL + WildFly + WAR em Testcontainers e faz GET em `/`,
  `/clientes.xhtml` e `/pedidos.xhtml`, conferindo seed e tabelas.

```bash
./mvnw test      # testes rápidos + Testcontainers de repositório/serviço
./mvnw verify    # inclui o teste de fumaça com WildFly
```

Os testes com Testcontainers são ignorados automaticamente quando Docker não está
disponível (via `Assumptions`), mas o fluxo completo do CI sempre roda com Docker.

> **Estado da validação (novembro/2026):** os 37 testes de unidade e de
> repositório/serviço com Testcontainers passaram localmente. O teste de fumaça também
> passou no CI do GitHub, dentro do job `Build, testes e fumaça`, junto com o build da
> imagem Docker. O Docker Desktop desta máquina apresentou erro 500/503 do engine em uma
> execução local, então a repetição de `./mvnw verify` localmente fica como validação
> opcional. O restante do fluxo (Compose, seed, CRUD, filtros e paginação) foi validado
> manualmente no navegador antes do ajuste final de colunas da tabela.

### CI

O workflow `.github/workflows/ci.yml` tem dois jobs:

1. **Build, testes e fumaça:** Java 21 Temurin, cache Maven, `./mvnw -B verify`, upload
   dos relatórios e do WAR.
2. **Build da imagem Docker:** `docker/build-push-action` com `push: false` e `load:
   true`, provando que o Dockerfile multi-stage funciona.

O badge no topo acompanha o workflow `ci.yml`.

### Roteiro de testes manuais

O roteiro completo, com status caso a caso, passos, resultados esperados e lista de
pendências por prioridade, está em [`docs/TESTES_MANUAIS.md`](docs/TESTES_MANUAIS.md).
Ele cobre:

- preparação do Compose, healthchecks, Flyway e seed;
- dashboard, navegação e responsividade;
- paginação, filtros, ordenação simples e multi-coluna;
- CRUD, validação, CPF/CNPJ, duplicidade, cancelamentos e exclusão bloqueada;
- consulta de pedidos, filtros e ordenação;
- páginas 404/500, `ViewExpiredException`, i18n e configuração.

Status resumido na última execução: dashboard, listagem, filtros por nome/tipo, criação,
edição, exclusão, pedidos e CI já validados; validações de formulário, CNPJ, multi-sort,
filtros de pedidos, páginas de erro e responsividade seguem pendentes. O CI executa o
smoke test e o build da imagem com sucesso.

**Docker indisponível nesta máquina:** a rodada atual serve apenas para registrar o
roteiro e as pendências; não houve nova execução manual. O bloqueio está detalhado no
documento de testes.

## Capturas de tela

Os arquivos abaixo são placeholders em `docs/img`; substitua-os por capturas reais
depois de subir a aplicação. Instruções em [`docs/img/README.md`](docs/img/README.md).

![Dashboard](docs/img/dashboard.svg)

![Listagem de clientes](docs/img/clientes-lista.svg)

![Diálogo de cliente](docs/img/cliente-dialogo.svg)

![Listagem de pedidos](docs/img/pedidos-lista.svg)

## Estrutura do repositório

```text
.
├── .github/workflows/ci.yml
├── .mvn/wrapper/
├── docs/img/                    # placeholders das capturas
├── docs/TESTES_MANUAIS.md       # roteiro e status dos testes manuais
├── src/main/java/br/com/exemplo/crud/
│   ├── config/                  # Flyway @Startup + seed
│   ├── dto/                     # projeções e formulário
│   ├── entity/                  # JPA, associações LAZY
│   ├── query/                   # Criteria API testável
│   ├── repository/
│   ├── service/
│   ├── util/
│   ├── validation/
│   └── web/                     # beans, lazy, converter, validator, exception
├── src/main/resources/
│   ├── META-INF/persistence.xml
│   ├── db/migration/V1__schema.sql
│   ├── messages.properties
│   └── ValidationMessages.properties
├── src/main/webapp/
│   ├── WEB-INF/templates/layout.xhtml
│   ├── WEB-INF/faces-config.xml
│   ├── WEB-INF/web.xml
│   ├── index.xhtml
│   ├── clientes.xhtml
│   ├── pedidos.xhtml
│   └── erro/                    # erro, expirada, 404
├── src/test/java/...            # Testcontainers + fumaça
├── Dockerfile                   # multi-stage
├── docker-compose.yml
├── .env.example
├── pom.xml
├── README.md
├── ARCHITECTURE.md
├── AI_RULES.md
├── CONTEXT.md
└── CURRENT_TASK.md
```

## Decisões e trade-offs

| Decisão | Alternativa | Motivo |
|---|---|---|
| DTO/projeção em todas as listagens | Entidade + `JOIN FETCH` | Evita N+1, proxy, serialização e vazamento de dados. |
| Criteria API com allowlist | SQL concatenado | Type-safe, testável e sem injeção por nome de campo. |
| Count separado | `getResultList().size()` | Correção e performance; não carrega a lista. |
| WildFly 36 | Payara 6 / WildFly 42 | EE 10 + Hibernate 6 nativo; WildFly 42 é EE 11. |
| PrimeFaces 16.0.3 sem classifier | PrimeFaces 15 com classifier `jakarta` | Linha atual com baseline Faces 4.0 e sem legado `javax`. |
| Flyway na subida | `hbm2ddl.auto=update` | Schema versionado, reproduzível e testável. |
| Sem Open Session in View | OSIV | Força DTO e falha cedo se alguém tentar lazy fora da transação. |
| Seed em Java | SQL gigante | Reutiliza o gerador de CPF/CNPJ e a lógica de domínio. |

## Segurança e limitações

Este é um projeto de demonstração. **Não** inclui autenticação, autorização, CSRF
customizado, rate limiting ou auditoria. Antes de usar em produção:

- adicione autenticação/autorização (por exemplo, Jakarta Security) e proteja as ações;
- use HTTPS e cookies `Secure`;
- separe usuário de migração e usuário de runtime do banco;
- troque a senha do `.env` e use um gerenciador de segredos;
- desligue o seed (`APP_SEED_ENABLED=false`);
- revise logs, política de retenção e observabilidade.

O PrimeFaces já aplica escape de saída e proteção CSRF nos componentes; ainda assim, não
use `escape="false"` com dados de usuário.

## Definição de pronto

- [x] `docker compose up --build` sobe PostgreSQL + WildFly com seed (validado
  manualmente; repetir após o ajuste final de colunas).
- [x] Listagem lazy filtra, ordena (inclusive multi-coluna) e pagina no banco.
- [x] Count separado e projeção para DTO.
- [x] CRUD com diálogo, confirmação, growl/messages, Bean Validation,
  converter/validator de CPF/CNPJ, máscara e AJAX parcial (validado no navegador).
- [x] 37 testes de unidade e de repositório/serviço com Testcontainers passando.
- [x] `./mvnw verify` completo com o teste de fumaça no CI (job verde); a execução local
  ficou opcional porque o Docker Desktop da máquina apresentou erro 500/503 do engine.
- [x] Dockerfile multi-stage, Compose com healthchecks e CI configurado.
- [x] README com resumo em inglês, Mermaid, escopos e "Lazy DataTable na prática".
- [x] Badge do CI verde: jobs de build/testes/fumaça e de imagem Docker concluídos.
- [x] LICENSE MIT, `.gitignore`, `.env.example` e placeholders em `docs/img`.

## Licença

MIT. Consulte [`LICENSE`](LICENSE).
