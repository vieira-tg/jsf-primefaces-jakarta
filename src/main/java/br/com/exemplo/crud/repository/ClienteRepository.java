package br.com.exemplo.crud.repository;

import br.com.exemplo.crud.dto.ClienteDTO;
import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.query.ClienteConsulta;
import br.com.exemplo.crud.query.FiltroCliente;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de clientes com consultas Criteria e projeção para DTO.
 */
@ApplicationScoped
public class ClienteRepository {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    /**
     * Construtor exigido pelo CDI.
     */
    public ClienteRepository() {
        // O EntityManager é injetado pelo container.
    }

    /**
     * Construtor usado nos testes, que fornecem o EntityManager manualmente.
     *
     * @param em EntityManager de teste
     */
    public ClienteRepository(EntityManager em) {
        this.em = em;
    }

    /**
     * Executa count e listagem paginada com os mesmos filtros.
     *
     * @param filtro      filtros de coluna
     * @param primeiro    índice do primeiro registro
     * @param tamanho     tamanho desejado da página
     * @param ordenacoes  ordenações do dataTable
     * @return página projetada e total
     */
    public ResultadoPagina<ClienteDTO> paginar(FiltroCliente filtro, int primeiro, int tamanho,
                                               List<Ordenacao> ordenacoes) {
        // Normaliza a paginação antes de tocar no banco.
        int primeiroSeguro = Math.max(primeiro, 0);
        int tamanhoSeguro = Math.min(Math.max(tamanho, 1), ClienteConsulta.TAMANHO_MAXIMO_PAGINA);

        CriteriaBuilder cb = em.getCriteriaBuilder();

        // Count separado, com os mesmos predicados da listagem.
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Cliente> countRoot = countQuery.from(Cliente.class);
        List<Predicate> predicadosCount = ClienteConsulta.predicados(cb, countRoot, filtro);
        countQuery.select(cb.count(countRoot));
        if (!predicadosCount.isEmpty()) {
            countQuery.where(predicadosCount.toArray(new Predicate[0]));
        }
        long total = em.createQuery(countQuery).getSingleResult();

        // Sem registros: não executa a segunda consulta.
        if (total == 0) {
            return new ResultadoPagina<>(List.of(), 0);
        }

        // Listagem projetada: somente as colunas usadas pela tabela.
        CriteriaQuery<ClienteDTO> listQuery = cb.createQuery(ClienteDTO.class);
        Root<Cliente> root = listQuery.from(Cliente.class);
        List<Predicate> predicadosLista = ClienteConsulta.predicados(cb, root, filtro);

        // Construtor do DTO recebe exatamente as colunas selecionadas.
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

        if (!predicadosLista.isEmpty()) {
            listQuery.where(predicadosLista.toArray(new Predicate[0]));
        }

        // Ordenação multi-coluna com allowlist e id como desempate.
        ClienteConsulta.aplicarOrdenacao(cb, listQuery, root, ordenacoes);

        TypedQuery<ClienteDTO> query = em.createQuery(listQuery)
                .setFirstResult(primeiroSeguro)
                .setMaxResults(tamanhoSeguro);

        List<ClienteDTO> itens = query.getResultList();
        return new ResultadoPagina<>(itens, total);
    }

    /**
     * Busca uma entidade por id.
     *
     * @param id identificador
     * @return cliente encontrado ou vazio
     */
    public Optional<Cliente> buscarPorId(Long id) {
        // find não dispara consulta para associações LAZY.
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Cliente.class, id));
    }

    /**
     * Busca cliente pelo documento sem máscara.
     *
     * @param valor documento com 11 ou 14 dígitos
     * @return cliente encontrado ou vazio
     */
    public Optional<Cliente> buscarPorDocumento(String valor) {
        // Documento vazio não pode existir; evita consulta desnecessária.
        if (valor == null || valor.isBlank()) {
            return Optional.empty();
        }

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Cliente> query = cb.createQuery(Cliente.class);
        Root<Cliente> root = query.from(Cliente.class);

        // Compara o valor embutido do documento, sem máscara.
        query.where(cb.equal(root.get("documento").get("valor"), valor));
        query.select(root);

        List<Cliente> resultados = em.createQuery(query).setMaxResults(1).getResultList();

        // Converte a lista (0..1) em Optional sem usar streams.
        if (resultados.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(resultados.get(0));
    }

    /**
     * Conta clientes com os filtros informados, sem carregar a lista.
     *
     * @param filtro filtros de coluna
     * @return total de clientes que atendem aos filtros
     */
    public long contar(FiltroCliente filtro) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Cliente> root = query.from(Cliente.class);
        List<Predicate> predicados = ClienteConsulta.predicados(cb, root, filtro);

        // A mesma montagem de predicados da listagem mantém count e página coerentes.
        query.select(cb.count(root));
        if (!predicados.isEmpty()) {
            query.where(predicados.toArray(new Predicate[0]));
        }

        return em.createQuery(query).getSingleResult();
    }

    /**
     * Conta todos os clientes.
     *
     * @return total de clientes
     */
    public long contarTodos() {
        return contar(FiltroCliente.vazio());
    }

    /**
     * Persiste um novo cliente.
     *
     * @param cliente cliente a persistir
     */
    public void persistir(Cliente cliente) {
        em.persist(cliente);
    }

    /**
     * Remove um cliente gerenciado.
     *
     * @param cliente cliente a remover
     */
    public void remover(Cliente cliente) {
        // merge cobre o caso de entidade destacada; contains evita merge desnecessário.
        Cliente gerenciado = em.contains(cliente) ? cliente : em.merge(cliente);
        em.remove(gerenciado);
    }
}
