# Testes manuais — jsf-primefaces-jakarta

Este documento é o roteiro de aceitação manual do projeto e o registro do que falta
validar. Ele complementa os testes automatizados (`./mvnw verify`).

> **Docker indisponível nesta máquina em 28/11/2026.** O Docker Desktop responde com
> erro 500/503 do engine. Por isso, **nenhuma execução manual nova foi feita nesta
> rodada** e não há tentativa de subir a aplicação agora. Os status abaixo refletem
> apenas o que já havia sido validado em execuções anteriores e o que permanece pendente.

- **Data da última atualização:** 28/11/2026
- **Commit de referência:** `7cfe38d` (depois deste documento, o hash pode avançar)
- **Aplicação:** <http://localhost:8080/>
- **Banco:** PostgreSQL 18.7 via Docker Compose
- **Seed:** 5.000 clientes fictícios e 7.500 pedidos
- **CI:** <https://github.com/vieira-tg/jsf-primefaces-jakarta/actions/workflows/ci.yml>

## Legenda

| Status | Significado |
|---|---|
| **OK** | Executado em rodada anterior e o resultado observado foi o esperado. |
| **PARCIAL** | Executado em parte; falta um cenário ou uma confirmação. |
| **PENDENTE** | Ainda não executado. |
| **BLOQUEADO** | Não foi possível executar por falha de ambiente (Docker Desktop). |

## Preparação

```bash
cp .env.example .env
# ajuste DB_PASSWORD se desejar
docker compose up --build
docker compose ps
```

Critérios de preparação:

- [ ] `postgres` com healthcheck `healthy`.
- [ ] `app` com healthcheck `healthy` e log `Deployed "ROOT.war"`.
- [ ] Log do `DevSeedService` com `Seed concluído: 5000 clientes e 7500 pedidos`.
- [ ] `http://localhost:8080/` responde HTTP 200.

Em Windows PowerShell:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

### Massa de teste esperada

| Consulta | Total esperado |
|---|---|
| Todos os clientes | 5.000 |
| Pessoas físicas | 3.500 |
| Pessoas jurídicas | 1.500 |
| Clientes inativos | 714 |
| Pedidos | 7.500 |

Dados úteis para os casos manuais:

| Uso | Valor |
|---|---|
| Cliente existente | `Cliente Demonstração 0001`, CPF `000.000.001-91` |
| Cliente com pedidos | `Cliente Demonstração 0002` (possui 2 pedidos) |
| PJ existente | `Empresa Demonstração 0007`, CNPJ `00.000.007/0001-03` |
| CPF válido para novo cadastro | `529.982.247-25` |
| CNPJ válido para novo cadastro | `11.222.333/0001-81` |
| CNPJ alternativo gerado | `00.099.999/0001-78` |

## Infraestrutura e inicialização

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| INF-01 | Subir app + banco | `docker compose up --build` | Containers `postgres` e `app` criados; app responde na 8080. | OK em execução anterior; repetir no Docker local | Logs e `docker compose ps` |
| INF-02 | Healthchecks | `docker compose ps` após 90 s | Postgres e app `healthy`. | OK em execução anterior | Saída do Compose |
| INF-03 | Flyway na subida | Ver logs do app | `Flyway concluído: 1 migração(ões) aplicada(s)`. | OK em execução anterior | Log do `DatabaseMigrator` |
| INF-04 | Seed idempotente | Subir, reiniciar o app | Seed só roda com tabela vazia; não duplica. | PENDENTE | Log do `DevSeedService` |
| INF-05 | Seed com 5.000/7.500 | Abrir dashboard | Cards mostram `5.000` clientes e `7.500` pedidos. | OK em execução anterior | Captura/console |
| INF-06 | Variáveis de ambiente | Alterar `DB_PASSWORD` no `.env` e recriar | App conecta com a nova senha; nenhum segredo no Git. | PENDENTE | `.env` local não versionado |

## Dashboard e navegação

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| DASH-01 | Dashboard | Abrir `/` | Título, resumo, cards e botões de navegação em pt-BR. | OK | Navegador |
| DASH-02 | Navegação | Clicar em Clientes e Pedidos | Páginas corretas, sem erro 404. | OK | Navegador |
| DASH-03 | Rodapé | Rolar até o fim | Texto de projeto fictício e sem vínculo com empresas. | OK | Navegador |
| DASH-04 | Responsividade | Reduzir a janela para ~390 px | Cabeçalho, cards e tabela continuam utilizáveis; tabela rola horizontalmente. | PENDENTE | Captura mobile |

## Clientes — listagem lazy

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| CLI-01 | Primeira página | Abrir `/clientes.xhtml` | 10 linhas; rodapé `Exibindo 1 a 10 de 5.000 registros`. | OK | Navegador |
| CLI-02 | Paginação | Clicar em “próxima página” | Rodapé `Exibindo 11 a 20...`; sem repetir registros. | OK | Navegador |
| CLI-03 | Página anterior | Voltar uma página | Retorna aos registros 1–10. | PENDENTE | Navegador |
| CLI-04 | Tamanho da página | Trocar para 25 e 50 | Tabela recarrega com a quantidade escolhida. | PENDENTE | Navegador |
| CLI-05 | Filtro por nome | Digitar `0001` no filtro Nome | Total `1`; linha `Cliente Demonstração 0001`. | OK | Navegador |
| CLI-06 | Filtro por tipo | Selecionar “Pessoa jurídica” | Total `1.500`; todas as linhas são PJ. | OK | Navegador |
| CLI-07 | Filtro por situação | Selecionar “Inativos” | Somente linhas com `Não`; total coerente com o seed. | PENDENTE | Navegador |
| CLI-08 | Filtro combinado | Cidade `Campinas` + UF `SP` + Ativos | Todos os resultados atendem aos três critérios. | PENDENTE | Navegador |
| CLI-09 | Filtro documento mascarado | Filtrar `000.000.001-91` | Retorna o cliente 0001. | PENDENTE | Navegador |
| CLI-10 | Filtro sem resultado | Digitar `zzzzzz` | `Nenhum registro encontrado` e total `0`. | PENDENTE | Navegador |
| CLI-11 | Limpar filtros | Apagar textos e voltar seleções para “Todos” | Lista volta a 5.000 registros. | PENDENTE | Navegador |
| CLI-12 | Ordenação simples | Clicar no cabeçalho Nome | Ordem alterna asc/desc e a página é recarregada pelo servidor. | PARCIAL: ordem observada; confirmar asc/desc | Navegador |
| CLI-13 | Ordenação multi-coluna | Ordenar Cidade e, com Shift, Nome | Ordenação composta; cidades iguais desempatadas por nome. | PENDENTE | Navegador |
| CLI-14 | Ordenação + paginação | Ordenar, ir para página 2 | A ordem se mantém e a paginação não repete registros. | PENDENTE | Navegador |
| CLI-15 | Filtro + count | Filtrar e observar rodapé | O total do count muda junto com o filtro. | OK (em CLI-05/06) | Navegador |

## Clientes — CRUD

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| CRUD-01 | Abrir novo cliente | Clicar em “Novo cliente” | Diálogo abre com tipo PF, UF SP, data atual e ativo marcado. | OK | Navegador |
| CRUD-02 | Criar cliente PF | Preencher nome, CPF válido, e-mail, cidade; salvar | Growl “Cliente salvo com sucesso”; linha aparece ao filtrar. | OK | Navegador |
| CRUD-03 | Validação de obrigatórios | Salvar formulário vazio | Diálogo permanece aberto; `p:messages` lista campos obrigatórios. | PENDENTE | Navegador |
| CRUD-04 | CPF inválido | Informar `111.111.111-11` | Validação impede salvar com mensagem de documento inválido. | PENDENTE | Navegador |
| CRUD-05 | CPF duplicado | Tentar salvar CPF `000.000.001-91` | Growl de documento duplicado; nada é gravado. | PENDENTE | Navegador |
| CRUD-06 | Criar PJ | Trocar tipo para PJ | Máscara muda para CNPJ; documento anterior é limpo se incompatível. | PENDENTE | Navegador |
| CRUD-07 | Criar PJ com CNPJ | CNPJ válido e único; salvar | Cliente PJ criado e exibido como “Pessoa jurídica”. | PENDENTE | Navegador |
| CRUD-08 | Editar | Abrir edição do cliente criado | Formulário carrega dados e CPF mascarado; alterar nome e salvar. | OK | Navegador |
| CRUD-09 | Persistência da edição | Filtrar o cliente editado | Nome novo aparece; versão não conflita. | OK | Navegador |
| CRUD-10 | Cancelar edição | Alterar campo e clicar em Cancelar | Nada é gravado; diálogo fecha. | PENDENTE | Navegador |
| CRUD-11 | Excluir sem pedidos | Excluir cliente criado; confirmar | Growl “Cliente excluído com sucesso”; total diminui. | OK | Navegador |
| CRUD-12 | Cancelar exclusão | Clicar em Excluir e depois Cancelar | Cliente permanece; nenhuma mensagem de exclusão. | PENDENTE | Navegador |
| CRUD-13 | Excluir com pedidos | Excluir cliente do seed com pedidos (ex.: 0002) | Growl “possui pedidos e não pode ser excluído”. | PENDENTE | Navegador |
| CRUD-14 | Conflito de versão | Editar o mesmo cliente em duas abas; salvar a segunda | Mensagem de versão conflitante; recarregar resolve. | PENDENTE | Navegador |
| CRUD-15 | Data futura | Informar data de cadastro futura | Validação impede salvar. | PENDENTE | Navegador |
| CRUD-16 | UF inválida | Forçar UF fora da lista | Componente impede; serviço também rejeita. | PENDENTE | Navegador/serviço |

## Pedidos — consulta lazy

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| PED-01 | Abrir pedidos | Abrir `/pedidos.xhtml` | 15 linhas; `PED-...`; nome do cliente projetado. | OK | Navegador |
| PED-02 | Paginação | Ir para a próxima página | `Exibindo 16 a 30 de 7.500` (ou equivalente). | PENDENTE | Navegador |
| PED-03 | Filtro por número | Filtrar `PED-000001` | Uma linha com o pedido. | PENDENTE | Navegador |
| PED-04 | Filtro por cliente | Filtrar parte de um nome do seed | Somente pedidos do cliente correspondente. | PENDENTE | Navegador |
| PED-05 | Filtro por status | Selecionar `ENTREGUE` | Somente pedidos entregues. | PENDENTE | Navegador |
| PED-06 | Ordenação por valor | Ordenar valor desc | Valores decrescentes. | PENDENTE | Navegador |
| PED-07 | Ordenação multi-coluna | Cliente asc + valor desc | Cliente ordenado; empates por valor desc. | PENDENTE | Navegador |
| PED-08 | Sem N+1 visual | Paginar rapidamente | Resposta consistente, sem linhas vazias ou erros de lazy. | PENDENTE | Navegador/log |

## Erros, sessão e i18n

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| ERR-01 | Página 404 | Abrir `/pagina-inexistente.xhtml` | Página amigável 404 (quando o mapeamento do servidor encaminhar). | PENDENTE | Navegador |
| ERR-02 | Página 500 | Forçar erro controlado em ambiente de teste | Página `/erro/erro.xhtml`, sem stack trace na tela. | PENDENTE | Navegador |
| ERR-03 | ViewExpiredException | Deixar a view expirar/redeploy e submeter | Redireciona para `/erro/expirada.xhtml` com mensagem. | PENDENTE | Navegador |
| ERR-04 | Erro de negócio | Excluir cliente com pedidos | Mensagem amigável no growl; sem erro 500. | PENDENTE (relacionado a CRUD-13) | Navegador |
| I18N-01 | pt-BR | Percorrer dashboard, clientes e pedidos | Labels, mensagens e status em português. | OK | Navegador |
| I18N-02 | Datas e moeda | Ver tabela/pedidos | Datas `dd/MM/yyyy`; valores `R$`. | OK | Navegador |
| I18N-03 | Validação traduzida | Enviar formulário inválido | Mensagens de Bean Validation em pt-BR. | PENDENTE | Navegador |

## Segurança e configuração

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| SEC-01 | Sem segredos no Git | `git grep` por senhas/tokens | Nenhum segredo real; apenas `.env.example` e credenciais efêmeras de teste. | OK | `git grep` em 28/11/2026 |
| SEC-02 | `.env` ignorado | `git status` com `.env` presente | `.env` não aparece. | OK | `git check-ignore` |
| SEC-03 | Escapes | Revisar XHTML | Sem `escape="false"` com dado de usuário. | OK | `git grep escape="false"`: nenhum resultado |
| SEC-04 | Seed em produção | `APP_SEED_ENABLED=false` | App sobe sem criar massa. | PENDENTE | Compose |
| SEC-05 | Autenticação | Acessar sem login | Fora do escopo; documentado como limitação. | OK (documentado) | README |

## CI e build

| ID | Caso | Passos | Resultado esperado | Status | Evidência |
|---|---|---|---|---|---|
| CI-01 | `mvn verify` no CI | Ver workflow `ci.yml` | Job `Build, testes e fumaça` verde. | OK | GitHub Actions, run `46199010172` |
| CI-02 | Build da imagem | Ver workflow `ci.yml` | Job `Build da imagem Docker` verde. | OK | GitHub Actions, run `46199010172` |
| CI-03 | 37 testes automatizados | `./mvnw test` | 37 testes verdes (unidade + Testcontainers). | OK | Relatórios locais |
| CI-04 | Smoke test | `SmokeIT` no CI | GET em `/`, `/clientes.xhtml`, `/pedidos.xhtml` com 200. | OK | CI |
| CI-05 | Build local do WAR | `./mvnw -DskipTests package` | WAR gerado em `target/`. | OK | Build local |

## Resultado consolidado

- **Nesta rodada:** nenhuma execução nova; o Docker Desktop está indisponível e a
  aplicação não foi levantada. O documento registra o roteiro e as pendências.
- **OK (rodadas anteriores):** dashboard, navegação, listagem inicial, paginação
  seguinte, filtro por nome, filtro por tipo, criação, edição, exclusão com confirmação,
  pedidos na primeira página, i18n de datas/moeda, CI e build da imagem.
- **PARCIAL:** ordenação simples (ordem observada, falta confirmar asc/desc de forma
  explícita).
- **PENDENTE:** casos de validação, CNPJ, filtros combinados, filtros de pedidos,
  multi-sort, cancelamentos, erro 404/500/ViewExpired, responsividade e segurança
  operacional.
- **BLOQUEADO no ambiente local:** repetição do Compose e do `./mvnw verify` após o
  ajuste visual final, porque o Docker Desktop apresenta erros 500/503 do engine. O CI
  do GitHub executou o `verify`, o smoke test e o build da imagem com sucesso.

## Pendências por prioridade

### Prioridade 1 — funcionalidades centrais ainda não cobertas manualmente

- [ ] **CRUD-03** — validação de campos obrigatórios.
- [ ] **CRUD-04** — CPF inválido (`111.111.111-11`).
- [ ] **CRUD-05** — CPF duplicado (`000.000.001-91`).
- [ ] **CRUD-06/07** — troca dinâmica de máscara e criação de PJ com CNPJ válido.
- [ ] **CRUD-12** — cancelar exclusão.
- [ ] **CRUD-13** — exclusão bloqueada de cliente com pedidos (cliente 0002).
- [ ] **CRUD-14** — conflito de versão em duas abas.
- [ ] **CRUD-15** — data de cadastro futura.
- [ ] **PED-03/04/05** — filtros de pedidos por número, cliente e status.

### Prioridade 2 — consulta e navegação

- [ ] **CLI-03/04** — página anterior e troca de 10/25/50 linhas.
- [ ] **CLI-07/08** — filtro de inativos e filtro combinado cidade + UF + ativo.
- [ ] **CLI-09/10/11** — documento mascarado, filtro sem resultado e limpeza de filtros.
- [ ] **CLI-12/13/14** — confirmação de ordenação asc/desc, multi-sort com Shift e
  ordenação + paginação.
- [ ] **PED-02/06/07/08** — paginação, ordenação por valor, multi-sort e ausência de N+1
  perceptível.
- [ ] **ERR-01/02/03/04** — 404, 500, `ViewExpiredException` e erro de negócio.
- [ ] **I18N-03** — mensagens de Bean Validation em pt-BR.

### Prioridade 3 — operação e apresentação

- [ ] **INF-04** — idempotência do seed em restart.
- [ ] **INF-06** — troca de `DB_PASSWORD` via `.env`.
- [ ] **DASH-04** — responsividade em ~390 px.
- [ ] **SEC-04** — subir com `APP_SEED_ENABLED=false`.
- [ ] Substituir os placeholders SVG de `docs/img` por capturas PNG reais.
- [ ] Repetir `./mvnw verify` localmente em Docker saudável (o CI já passou).

## Bloqueio atual

- Docker Desktop: `request returned 500 Internal Server Error` nas rotas de `info`,
  `containers/json` e `compose ps`.
- Nenhuma alteração de código é necessária para esse bloqueio; é ambiente local.
- A validação manual deve ser retomada quando `docker info` responder normalmente e
  `docker compose up --build` concluir com os dois serviços `healthy`.

## Como atualizar este documento

1. Execute o caso com a aplicação em um Docker saudável.
2. Troque o status para **OK**, **PARCIAL**, **PENDENTE** ou **BLOQUEADO**.
3. Registre a evidência (URL, captura, trecho de log, commit).
4. Se um caso revelar defeito, abra uma issue e referencie o ID aqui.
5. Ao final, atualize `CURRENT_TASK.md` e a seção “Definição de pronto” do README.
