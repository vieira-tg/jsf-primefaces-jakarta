# AI_RULES.md — Regras permanentes do projeto

Este arquivo é a fonte de verdade para qualquer pessoa (ou agente de IA) que altere o
`jsf-primefaces-jakarta`. As regras abaixo não são sugestões: valem para todo o código,
teste, documentação e infraestrutura.

## 1. Objetivo do repositório

Demonstrar, em um projeto público de portfólio, uma aplicação CRUD moderna com Jakarta
Faces 4.0, CDI 4, Jakarta Persistence 3.1 e PrimeFaces, sem práticas legadas de JSF.
O domínio é **100% fictício**: clientes e pedidos genéricos, sem qualquer vínculo com
empresa, pessoa ou base de dados real.

## 2. Regras fixas (invioláveis)

1. **Toda associação JPA é `FetchType.LAZY`.** Vale para `@OneToMany`, `@ManyToOne`,
   `@OneToOne` e `@ManyToMany`. Não existe "só nessa tela pode ser EAGER".
2. **Listagens usam DTO ou projeção.** Nenhuma tela recebe entidade JPA com associações
   carregadas. Entidades só circulam dentro de serviço/repositório e em formulários
   convertidos explicitamente.
3. **Beans de tela são `@Named` + `@ViewScoped`** (`jakarta.faces.view.ViewScoped`).
   Não usar `@RequestScoped` nem `@SessionScoped` para estado de tela.
4. **Lógica de negócio usa `for` explícito e comentário inline em cada passo.**
   Proibido usar cadeias de `stream()`, `map()`, `filter()`, `collect()` etc. em regra
   de negócio, seed, validação ou montagem de dados. Laços devem ser legíveis.
5. **Nenhum segredo no código.** Configuração sensível vem de variáveis de ambiente;
   o repositório mantém apenas `.env.example` com valores de exemplo.
6. **Não inventar versões.** Antes de fixar qualquer dependência, conferir a versão
   estável atual e a compatibilidade (Jakarta Faces, servidor, Java, PrimeFaces).
7. **Commits pequenos, em português**, no padrão Conventional Commits:
   `feat:`, `fix:`, `docs:`, `test:`, `ci:`, `chore:`.
8. **Rodar build e testes ao fim de cada etapa.** Não acumular código quebrado.
9. **Documentação, Javadoc e comentários em português (Brasil).** Identificadores de
   código podem seguir o inglês técnico consagrado (`Cliente`, `Pedido`, `Repository`).
10. **Nada de dados reais.** CPF/CNPJ são sintéticos, gerados por algoritmo e usados
    apenas para demonstração. Nomes, e-mails e cidades são fictícios ou genéricos.

## 3. Camadas e responsabilidades

```
view (XHTML/Facelets)
  -> bean (@Named @ViewScoped)
    -> service (@ApplicationScoped @Transactional)
      -> repository (@ApplicationScoped, EntityManager)
        -> entity / DTO / query
```

- **view**: apenas marcação Facelets, templates `ui:composition`, i18n e validação de
  apresentação. Sem lógica de negócio.
- **bean**: estado da tela, ações, mensagens e navegação. Não monta SQL/Criteria e não
  carrega listas completas.
- **service**: regras de negócio, transação e orquestração. Usa `for` + comentários.
- **repository**: acesso a dados com `EntityManager`, Criteria API e JPQL. Não conhece
  `FacesContext`.
- **entity**: mapeamento JPA. Associações sempre `LAZY`; sem getters que convidem a
  navegação fora de transação.
- **dto**: dados de leitura e formulário. Records para projeções; classe com Bean
  Validation para formulário.

## 4. Regras para `p:dataTable` lazy

- `lazy="true"` e `LazyDataModel` próprio.
- `load(first, pageSize, sortBy, filterBy)` deve:
  1. traduzir filtros e ordenações para objetos de consulta (`FiltroCliente`,
     `Ordenacao`) por allowlist de campos;
  2. chamar o serviço;
  3. definir `rowCount` com o total do count;
  4. devolver somente a página.
- **Count separado**, com os mesmos filtros da listagem. Nunca usar
  `getResultList().size()` para o total.
- **Nunca** carregar a lista inteira em memória, nem filtrar/ordenar em Java.
- Paginação no banco: `setFirstResult` + `setMaxResults`. Tamanho de página limitado
  (máximo 100) para evitar abuso.
- Ordenação multi-coluna no banco, com desempate determinístico por `id`.
- Filtros por coluna executados no banco (LIKE/equals), com normalização de texto,
  documento, UF e enums.
- Ordenação/filtro por associação (pedidos -> cliente) usa `JOIN` e projeção; não
  dispara consulta por linha.

## 5. Regras de persistência e transação

- `@PersistenceContext` no repositório; `EntityManager` é proxy gerenciado.
- Serviços transacionais: `@ApplicationScoped` + `@Transactional`
  (`jakarta.transaction.Transactional`).
- Operações de escrita em um único método de serviço; não abrir transação no bean.
- Não usar "Open Session in View". A view recebe DTO pronto.
- Evitar N+1:
  - listagens com `cb.construct`/projeção;
  - quando a associação é necessária, `JOIN` explícito na consulta;
  - nunca iterar entidades e acessar coleções LAZY.
- `LazyInitializationException` é bug de arquitetura, não motivo para trocar para EAGER.

## 6. Escopos

| Escopo | Uso correto | Erro comum |
|---|---|---|
| `@ViewScoped` | Bean de tela, estado do formulário, lazy model, diálogo | `@RequestScoped` perde estado a cada AJAX; `@SessionScoped` compartilha dados entre abas/usuários |
| `@ApplicationScoped` | Serviços, repositórios, utilitários, seed | Guardar estado de tela aqui (vaza entre usuários) |
| `@Dependent` | Objetos auxiliares de vida curta | Usar em bean de tela sem entender o ciclo |
| `@Singleton` + `@Startup` (EJB) | Bootstrap único (Flyway) | Colocar lógica de tela em singleton |
| `@RequestScoped` | Filtro/credencial de uma única requisição, se necessário | Usar como bean de listagem/edição |

## 7. Segurança e configuração

- Sem credenciais, tokens ou senhas reais no Git.
- `.env` é ignorado; `.env.example` documenta as chaves.
- Datasource configurado por variáveis de ambiente no container.
- Saída HTML escapada por padrão (não usar `escape="false"` sem necessidade).
- Não expor stack trace ao usuário; logar no servidor e mostrar página amigável.
- O projeto é uma demonstração: não inclui autenticação/autorização; isso deve ficar
  explícito no README.

## 8. Qualidade, build e testes

- Java 21, Maven WAR, UTF-8.
- `./mvnw verify` deve passar (unitários + Testcontainers + fumaça).
- Testcontainers para PostgreSQL; testes de consulta cobrem filtro, ordenação,
  paginação e count.
- Teste de fumaça sobe o container da aplicação e faz GET na página inicial e na
  listagem.
- Sem `System.out.println`; usar `java.util.logging`.
- Sem warnings de compilação relevantes; sem APIs removidas.

## 9. Fluxo de trabalho

1. Ler `CONTEXT.md` e `CURRENT_TASK.md` antes de começar.
2. Atualizar `CURRENT_TASK.md` ao iniciar/encerrar uma etapa.
3. Implementar em passos pequenos.
4. Rodar `mvn -q -DskipTests package` após etapas de código e `./mvnw verify` ao final
   de etapas com testes.
5. Fazer commit pequeno e descritivo ao final de cada etapa.
6. Atualizar README/ARCHITECTURE quando uma decisão mudar.
7. Se houver dúvida de requisito ou versão, perguntar antes de implementar.

## 10. Definição de pronto

- `docker compose up` sobe app + PostgreSQL, aplica Flyway e cria o seed.
- A listagem de clientes filtra, ordena (inclusive multi-coluna) e pagina no banco.
- CRUD completo com diálogo, confirmação, growl/messages, Bean Validation,
  validadores/converters de CPF/CNPJ, máscara e AJAX parcial.
- `./mvnw verify` passa.
- CI verde e badge no README.
- README completo, em português, com resumo em inglês no topo, diagrama Mermaid,
  quadro de escopos e seção "Lazy DataTable na prática".
- Nenhum dado ou código de empresa real.
