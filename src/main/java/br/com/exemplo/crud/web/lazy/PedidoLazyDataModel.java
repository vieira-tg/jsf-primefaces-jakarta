package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.dto.PedidoDTO;
import br.com.exemplo.crud.query.FiltroPedido;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.service.PedidoService;

import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Lazy model da tabela de pedidos.
 */
public class PedidoLazyDataModel extends LazyDataModel<PedidoDTO> implements Serializable {

    private static final long serialVersionUID = 1L;

    private final PedidoService pedidoService;

    public PedidoLazyDataModel(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Override
    public int count(Map<String, FilterMeta> filterBy) {
        // Count dedicado, com o mesmo join e filtros da listagem.
        FiltroPedido filtro = FiltrosPedido.de(filterBy);
        long total = pedidoService.contar(filtro);
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    @Override
    public List<PedidoDTO> load(int first, int pageSize, Map<String, SortMeta> sortBy,
                                Map<String, FilterMeta> filterBy) {
        // 1. Traduz os filtros de coluna.
        FiltroPedido filtro = FiltrosPedido.de(filterBy);

        // 2. Traduz a ordenação multi-coluna.
        List<Ordenacao> ordenacoes = Ordenacoes.de(sortBy);

        // 3. Executa count + listagem projetada no serviço.
        ResultadoPagina<PedidoDTO> pagina = pedidoService.paginar(filtro, first, pageSize, ordenacoes);

        // 4. Atualiza o total da tabela.
        setRowCount((int) Math.min(pagina.total(), Integer.MAX_VALUE));

        // 5. Devolve a página projetada.
        return pagina.itens();
    }

    @Override
    public String getRowKey(PedidoDTO pedido) {
        return pedido.getId() == null ? null : pedido.getId().toString();
    }
}
