package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.dto.ClienteDTO;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.query.FiltroCliente;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.service.ClienteService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("LazyDataModel de clientes")
class ClienteLazyDataModelTest {

    @Test
    @DisplayName("repassa página, filtros e ordenação e define o rowCount")
    void deveDelegarAoService() {
        ServicoFake servico = new ServicoFake();
        ClienteLazyDataModel model = new ClienteLazyDataModel(servico);

        Map<String, FilterMeta> filtros = Map.of("nome",
                FilterMeta.builder().field("nome").filterValue("Alfa").build());
        Map<String, SortMeta> ordenacoes = Map.of("nome",
                SortMeta.builder().field("nome").order(SortOrder.ASCENDING).priority(0).build());

        List<ClienteDTO> itens = model.load(10, 25, ordenacoes, filtros);

        // A página e os metadados chegam intactos ao serviço.
        assertEquals(10, servico.primeiro);
        assertEquals(25, servico.tamanho);
        assertEquals("Alfa", servico.filtro.nome());
        assertEquals(1, servico.ordenacoes.size());
        assertEquals("nome", servico.ordenacoes.get(0).campo());

        // O total vem do count separado, não do tamanho da lista.
        assertEquals(42, model.getRowCount());
        assertEquals(2, itens.size());
        assertNotNull(model.getRowKey(itens.get(0)));
    }

    @Test
    @DisplayName("count usa o filtro recebido")
    void deveContarComFiltro() {
        ServicoFake servico = new ServicoFake();
        ClienteLazyDataModel model = new ClienteLazyDataModel(servico);

        Map<String, FilterMeta> filtros = Map.of("tipoPessoa",
                FilterMeta.builder().field("tipoPessoa").filterValue(TipoPessoa.JURIDICA).build());

        int total = model.count(filtros);

        assertEquals(42, total);
        assertEquals(TipoPessoa.JURIDICA, servico.filtro.tipoPessoa());
    }

    private static final class ServicoFake extends ClienteService {

        private int primeiro;
        private int tamanho;
        private FiltroCliente filtro;
        private List<Ordenacao> ordenacoes;

        @Override
        public ResultadoPagina<ClienteDTO> paginar(FiltroCliente filtro, int primeiro, int tamanho,
                                                   List<Ordenacao> ordenacoes) {
            this.filtro = filtro;
            this.primeiro = primeiro;
            this.tamanho = tamanho;
            this.ordenacoes = ordenacoes;

            ClienteDTO primeiroItem = new ClienteDTO(1L, "Alfa 01", TipoPessoa.FISICA,
                    "00000000000", "a@exemplo.test", "São Paulo", "SP",
                    LocalDate.of(2024, 1, 1), true, 0L);
            ClienteDTO segundoItem = new ClienteDTO(2L, "Alfa 02", TipoPessoa.FISICA,
                    "00000000001", "b@exemplo.test", "São Paulo", "SP",
                    LocalDate.of(2024, 1, 2), true, 0L);

            return new ResultadoPagina<>(List.of(primeiroItem, segundoItem), 42);
        }

        @Override
        public long contar(FiltroCliente filtro) {
            this.filtro = filtro;
            return 42;
        }
    }
}
