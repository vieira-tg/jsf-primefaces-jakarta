package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.dto.ClienteDTO;
import br.com.exemplo.crud.query.FiltroCliente;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.service.ClienteService;

import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Lazy model da tabela de clientes.
 *
 * <p>O model é fino de propósito: traduz os metadados do PrimeFaces, delega ao serviço
 * e define o total retornado pelo count. A montagem da consulta fica em
 * {@code ClienteConsulta}, testável fora da camada web.</p>
 */
public class ClienteLazyDataModel extends LazyDataModel<ClienteDTO> implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ClienteService clienteService;

    public ClienteLazyDataModel(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Override
    public int count(Map<String, FilterMeta> filterBy) {
        // Count dedicado, com os mesmos filtros da listagem.
        FiltroCliente filtro = FiltrosCliente.de(filterBy);
        long total = clienteService.contar(filtro);
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    @Override
    public List<ClienteDTO> load(int first, int pageSize, Map<String, SortMeta> sortBy,
                                 Map<String, FilterMeta> filterBy) {
        // 1. Traduz filtros do PrimeFaces para o filtro de domínio.
        FiltroCliente filtro = FiltrosCliente.de(filterBy);

        // 2. Traduz a ordenação multi-coluna para a allowlist da consulta.
        List<Ordenacao> ordenacoes = Ordenacoes.de(sortBy);

        // 3. Pede ao serviço apenas a página atual e o total.
        ResultadoPagina<ClienteDTO> pagina = clienteService.paginar(filtro, first, pageSize, ordenacoes);

        // 4. Informa ao dataTable o total do count separado.
        setRowCount((int) Math.min(pagina.total(), Integer.MAX_VALUE));

        // 5. Devolve somente os DTOs da página.
        return pagina.itens();
    }

    @Override
    public String getRowKey(ClienteDTO cliente) {
        // A chave estável é o id; o DTO não é uma entidade gerenciada.
        return cliente.getId() == null ? null : cliente.getId().toString();
    }
}
