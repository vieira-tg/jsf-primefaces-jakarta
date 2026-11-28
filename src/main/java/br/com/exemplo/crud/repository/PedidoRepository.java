package br.com.exemplo.crud.repository;

import br.com.exemplo.crud.dto.PedidoDTO;
import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.Pedido;
import br.com.exemplo.crud.query.FiltroPedido;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.PedidoConsulta;
import br.com.exemplo.crud.query.ResultadoPagina;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.List;

/**
 * Repositório de pedidos com consulta projetada e join explícito com cliente.
 */
@ApplicationScoped
public class PedidoRepository {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    /**
     * Construtor exigido pelo CDI.
     */
    public PedidoRepository() {
        // O EntityManager é injetado pelo container.
    }

    /**
     * Construtor usado nos testes.
     *
     * @param em EntityManager de teste
     */
    public PedidoRepository(EntityManager em) {
        this.em = em;
    }

    /**
     * Executa count e listagem paginada de pedidos.
     *
     * @param filtro     filtros de coluna
     * @param primeiro   índice do primeiro registro
     * @param tamanho    tamanho desejado da página
     * @param ordenacoes ordenações do dataTable
     * @return página projetada e total
     */
    public ResultadoPagina<PedidoDTO> paginar(FiltroPedido filtro, int primeiro, int tamanho,
                                              List<Ordenacao> ordenacoes) {
        // Normaliza a paginação antes de consultar.
        int primeiroSeguro = Math.max(primeiro, 0);
        int tamanhoSeguro = Math.min(Math.max(tamanho, 1), 100);

        CriteriaBuilder cb = em.getCriteriaBuilder();

        // Count separado com o mesmo join e os mesmos filtros.
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Pedido> countRoot = countQuery.from(Pedido.class);
        Join<Pedido, Cliente> countCliente = PedidoConsulta.joinCliente(countRoot);
        List<Predicate> predicadosCount = PedidoConsulta.predicados(cb, countRoot, countCliente, filtro);
        countQuery.select(cb.count(countRoot));
        if (!predicadosCount.isEmpty()) {
            countQuery.where(predicadosCount.toArray(new Predicate[0]));
        }
        long total = em.createQuery(countQuery).getSingleResult();

        // Sem registros: evita a consulta de listagem.
        if (total == 0) {
            return new ResultadoPagina<>(List.of(), 0);
        }

        // Listagem projetada: cliente.nome vem do join, sem consulta por linha.
        CriteriaQuery<PedidoDTO> listQuery = cb.createQuery(PedidoDTO.class);
        Root<Pedido> root = listQuery.from(Pedido.class);
        Join<Pedido, Cliente> cliente = PedidoConsulta.joinCliente(root);
        List<Predicate> predicadosLista = PedidoConsulta.predicados(cb, root, cliente, filtro);

        listQuery.select(cb.construct(PedidoDTO.class,
                root.get("id"),
                root.get("numero"),
                cliente.get("nome"),
                root.get("dataPedido"),
                root.get("valorTotal"),
                root.get("status")));

        if (!predicadosLista.isEmpty()) {
            listQuery.where(predicadosLista.toArray(new Predicate[0]));
        }

        // Ordenação multi-coluna com allowlist e id como desempate.
        PedidoConsulta.aplicarOrdenacao(cb, listQuery, root, cliente, ordenacoes);

        TypedQuery<PedidoDTO> query = em.createQuery(listQuery)
                .setFirstResult(primeiroSeguro)
                .setMaxResults(tamanhoSeguro);

        return new ResultadoPagina<>(query.getResultList(), total);
    }

    /**
     * Conta pedidos de um cliente.
     *
     * @param clienteId identificador do cliente
     * @return quantidade de pedidos
     */
    public long contarPorCliente(Long clienteId) {
        // Contagem sem carregar a coleção LAZY do cliente.
        if (clienteId == null) {
            return 0;
        }

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Pedido> root = query.from(Pedido.class);

        // Caminho pela FK, sem join desnecessário.
        query.select(cb.count(root));
        query.where(cb.equal(root.get("cliente").get("id"), clienteId));

        return em.createQuery(query).getSingleResult();
    }

    /**
     * Conta pedidos com os filtros informados, sem carregar a lista.
     *
     * @param filtro filtros de coluna
     * @return total de pedidos que atendem aos filtros
     */
    public long contar(FiltroPedido filtro) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Pedido> root = query.from(Pedido.class);
        Join<Pedido, Cliente> cliente = PedidoConsulta.joinCliente(root);
        List<Predicate> predicados = PedidoConsulta.predicados(cb, root, cliente, filtro);

        // O join é necessário porque o filtro pode usar cliente.nome.
        query.select(cb.count(root));
        if (!predicados.isEmpty()) {
            query.where(predicados.toArray(new Predicate[0]));
        }

        return em.createQuery(query).getSingleResult();
    }

    /**
     * Conta todos os pedidos.
     *
     * @return total de pedidos
     */
    public long contarTodos() {
        return contar(FiltroPedido.vazio());
    }

    /**
     * Persiste um pedido do seed.
     *
     * @param pedido pedido a persistir
     */
    public void persistir(Pedido pedido) {
        em.persist(pedido);
    }
}
