# CONTEXT.md — Contexto do projeto

## Identidade

- **Repositório:** `jsf-primefaces-jakarta`
- **Remoto:** <https://github.com/vieira-tg/jsf-primefaces-jakarta>
- **Tipo:** projeto público de portfólio, sem vínculo com empresa ou cliente real.
- **Idioma:** documentação, comentários, Javadoc e UI em português (Brasil); resumo em
  inglês no topo do README.
- **Domínio:** cadastro de **Clientes** e consulta de **Pedidos**, ambos fictícios.

## Problema que o projeto resolve

Demonstrar como escrever JSF/Jakarta Faces moderno em Jakarta EE 10:

- Views Facelets com templates e componentes PrimeFaces.
- Beans `@ViewScoped` com estado de tela correto.
- CDI 4 e transações declarativas.
- JPA 3.1 com Hibernate 6, associações LAZY e consultas projetadas.
- `p:dataTable` lazy com paginação, ordenação multi-coluna e filtros por coluna
  executados no banco.
- Bean Validation 3, converters/validadores JSF para CPF/CNPJ sintéticos.
- Flyway na subida, seed de aproximadamente 5.000 clientes.
- Docker, Docker Compose, Testcontainers e GitHub Actions.

## Público-alvo

- Desenvolvedores que estão saindo de JSF legado (`javax.*`, managed beans,
  `@RequestScoped` em telas, listas em memória).
- Avaliadores técnicos de portfólio.
- Pessoas que querem um exemplo pequeno, mas completo, de Jakarta EE 10 com JSF.

## Escopo

### Dentro do escopo

- CRUD de Clientes (criar, listar, editar, excluir).
- Consulta de Pedidos (listagem lazy somente leitura).
- Filtros por coluna e ordenação multi-coluna no banco.
- Count separado da listagem.
- Validação de CPF/CNPJ fictícios por algoritmo.
- Layout responsivo básico e i18n pt-BR.
- Tratamento global de erros, inclusive `ViewExpiredException`.
- Migrações Flyway e seed de desenvolvimento.
- Testes de repositório, serviço, consulta e fumaça.
- Dockerfile multi-stage, Compose, CI.

### Fora do escopo

- Autenticação, autorização, login, multiusuário real.
- Cadastro/edição de Pedidos (apenas consulta).
- Relatórios, exportação, upload, e-mail, integrações externas.
- Regras fiscais reais, emissão de nota, cálculo de imposto.
- Dados reais de pessoas ou empresas.
- Microserviços, mensageria, Kubernetes.

## Glossário

| Termo | Significado |
|---|---|
| Cliente | Pessoa física ou jurídica fictícia cadastrada na demonstração. |
| Pedido | Registro fictício de venda vinculado a um cliente. |
| Documento | CPF (11 dígitos) ou CNPJ (14 dígitos) sintético, válido pelo algoritmo oficial. |
| Lazy model | Implementação de `LazyDataModel` que entrega ao PrimeFaces apenas a página atual. |
| Projeção | Consulta que seleciona colunas e monta um DTO, sem carregar entidade gerenciada. |
| Seed | Carga inicial de dados fictícios para desenvolvimento. |
| Count | Consulta `count` separada, com os mesmos filtros da listagem. |

## Dados sintéticos

- Nomes: `Cliente Demonstração 0001`, `Cliente Demonstração 0002`, ...
- E-mails: `cliente0001@exemplo.test` (TLD reservado `.test`).
- Cidades: nomes geográficos públicos e genéricos; não representam clientes reais.
- CPF/CNPJ: gerados por algoritmo a partir de um sequencial. Não correspondem a
  cadastros reais; são apenas massa de teste.
- Pedidos: números `PED-000001`, valores e datas determinísticos.
- Nenhum dado é importado de base externa.

## Versões verificadas (novembro/2026)

| Tecnologia | Versão | Observação |
|---|---|---|
| Java | 21 (LTS) | Compilação e runtime. |
| Maven | 3.9.16 (wrapper 3.3.4) | Build WAR. |
| Jakarta EE | 10.0.0 | `jakarta.jakartaee-api` provided. |
| Jakarta Faces | 4.0 | Fornecido pelo WildFly 36. |
| CDI | 4.0 | Fornecido pelo WildFly 36. |
| Jakarta Persistence | 3.1 | Fornecido pelo WildFly 36. |
| Bean Validation | 3.0 | Fornecido pelo WildFly 36. |
| PrimeFaces | 16.0.3 | Baseline Jakarta Faces 4.0; artefato sem classifier. |
| Hibernate ORM | 6.6.x (servidor) | WildFly 36 traz Hibernate 6; testes usam 6.6.59.Final. |
| WildFly | 36.0.1.Final | EE 10 certificado em Java 17/21; imagem `-jdk21`. |
| PostgreSQL | 18.7 | Imagem `postgres:18.7-alpine`. |
| Flyway | 13.13.0 | `flyway-core` + `flyway-database-postgresql`. |
| Testcontainers | 1.21.4 | Última linha 1.x estável com módulo `postgresql`. |
| JUnit | 5.14.5 | Linha JUnit 5 (requisito). |
| PostgreSQL JDBC | 42.7.15 | Módulo JBoss e testes. |

### Por que WildFly 36 e não Payara 6?

- O WildFly 36 é uma implementação certificada de Jakarta EE 10 em Java 21.
- Ele já fornece **Hibernate ORM 6** como provider JPA, então o WAR não precisa empacotar
  provider nem configurar `provider` manually.
- É a última linha **standard** do WildFly com Jakarta EE 10: a partir do WildFly 37 o
  servidor padrão passou a EE 11; as variantes EE 10 dos releases 40/41 foram
  descontinuadas no 42. Fixar o 36 é uma decisão consciente e documentada.
- Payara 6 também é EE 10, mas usa EclipseLink por padrão; atender ao requisito
  "Hibernate 6" exigiria empacotar/configurar o provider no WAR, aumentando o risco e o
  ruído do exemplo.

## Decisões arquiteturais

1. **DTO/projeção em todas as listagens.** Evita N+1, `LazyInitializationException` e
   serialização de entidades.
2. **Associações LAZY, sem Open Session in View.** A view nunca navega em associação.
3. **Criteria API com allowlist de campos.** Filtros/ordenações vêm do cliente e são
   traduzidos para caminhos conhecidos; nada de concatenar SQL.
4. **Count separado.** O total é calculado com os mesmos predicados, sem carregar a
   lista.
5. **Lazy model fino.** O `LazyDataModel` só traduz `SortMeta`/`FilterMeta` e delega ao
   serviço; a montagem da consulta fica em `ClienteConsulta`/`PedidoConsulta`,
   testável fora do bean.
6. **Flyway em bean EJB `@Singleton` + `@Startup`.** Migração única na subida; seed
   dev-only via configuração.
7. **WildFly 36 + Hibernate 6 do servidor.** Menos dependências no WAR; testes usam
   Hibernate standalone.
8. **Testcontainers com PostgreSQL real.** Consultas Criteria/JPQL são validadas no
   banco de verdade, não em H2.

## Variáveis de ambiente

| Variável | Padrão | Uso |
|---|---|---|
| `DB_HOST` | `localhost` | Host do PostgreSQL. |
| `DB_PORT` | `5432` | Porta. |
| `DB_NAME` | `crud_demo` | Banco. |
| `DB_USER` | `crud` | Usuário. |
| `DB_PASSWORD` | — (obrigatória) | Senha; nunca commitar. |
| `APP_SEED_ENABLED` | `false` | Liga o seed de desenvolvimento. |
| `APP_SEED_CLIENTES` | `5000` | Quantidade de clientes do seed. |

## Critérios de aceite

- `docker compose up` sobe a aplicação com seed.
- A listagem lazy filtra e ordena no banco, com count correto.
- CRUD funciona com diálogo, confirmação e mensagens.
- `./mvnw verify` passa.
- CI verde e badge no README.
- README completo, com resumo em inglês, Mermaid, escopos e "Lazy DataTable na prática".
