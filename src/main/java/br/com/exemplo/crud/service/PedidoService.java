package br.com.exemplo.crud.service;

import br.com.exemplo.crud.dto.PedidoDTO;
import br.com.exemplo.crud.query.FiltroPedido;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.repository.PedidoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Consultas de pedidos.
 */
@ApplicationScoped
@Transactional
public class PedidoService {

    @Inject
    private PedidoRepository pedidoRepository;

    /**
     * Construtor exigido pelo CDI.
     */
    public PedidoService() {
        // Dependência injetada pelo container.
    }

    /**
     * Construtor usado nos testes.
     *
     * @param pedidoRepository repositório de pedidos
     */
    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * Lista uma página de pedidos.
     *
     * @param filtro     filtros de coluna
     * @param primeiro   primeiro registro
     * @param tamanho    tamanho da página
     * @param ordenacoes ordenações
     * @return página projetada
     */
    public ResultadoPagina<PedidoDTO> paginar(FiltroPedido filtro, int primeiro, int tamanho,
                                              List<Ordenacao> ordenacoes) {
        return pedidoRepository.paginar(filtro, primeiro, tamanho, ordenacoes);
    }

    /**
     * Conta pedidos com os filtros informados.
     *
     * @param filtro filtros de coluna
     * @return total de pedidos
     */
    public long contar(FiltroPedido filtro) {
        return pedidoRepository.contar(filtro);
    }

    /**
     * Conta pedidos para o dashboard.
     *
     * @return total de pedidos
     */
    public long contarTodos() {
        return pedidoRepository.contarTodos();
    }
}
