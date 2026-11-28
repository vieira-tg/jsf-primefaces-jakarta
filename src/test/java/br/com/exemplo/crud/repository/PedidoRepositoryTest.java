package br.com.exemplo.crud.repository;

import br.com.exemplo.crud.dto.PedidoDTO;
import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.query.FiltroPedido;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.support.PostgresTestSupport;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Repositório de pedidos (PostgreSQL real)")
class PedidoRepositoryTest extends PostgresTestSupport {

    private PedidoRepository repository;
    private Cliente alfa;
    private Cliente beta;
    private Cliente gama;

    @BeforeEach
    void criarCenario() {
        repository = new PedidoRepository(em);

        // Três clientes para exercitar o join e o filtro por nome.
        alfa = criarCliente(101, "Alfa Ltda", "São Paulo", "SP", TipoPessoa.JURIDICA,
                true, LocalDate.of(2024, 1, 1));
        beta = criarCliente(102, "Beta Ltda", "Campinas", "SP", TipoPessoa.JURIDICA,
                true, LocalDate.of(2024, 1, 2));
        gama = criarCliente(103, "Gama Ltda", "Curitiba", "PR", TipoPessoa.JURIDICA,
                true, LocalDate.of(2024, 1, 3));

        Cliente[] clientes = {alfa, beta, gama};
        PedidoStatus[] status = PedidoStatus.values();

        // Vinte pedidos com valores, datas e status previsíveis.
        for (int i = 1; i <= 20; i++) {
            Cliente cliente = clientes[(i - 1) % clientes.length];
            criarPedido(cliente,
                    String.format("PED-%03d", i),
                    LocalDate.of(2024, 2, 1).plusDays(i),
                    BigDecimal.valueOf(100L + i),
                    status[i % status.length]);
        }

        flushELimpar();
    }

    @Test
    @DisplayName("pagina pedidos com nome do cliente projetado")
    void devePaginarComJoinProjetado() {
        ResultadoPagina<PedidoDTO> pagina = repository.paginar(FiltroPedido.vazio(), 0, 7, List.of());

        assertEquals(20L, pagina.total());
        assertEquals(7, pagina.itens().size());
        for (PedidoDTO pedido : pagina.itens()) {
            // O nome veio do join, sem lazy loading por linha.
            assertTrue(pedido.getClienteNome() != null && !pedido.getClienteNome().isBlank());
            assertTrue(pedido.getNumero().startsWith("PED-"));
        }
    }

    @Test
    @DisplayName("filtra por nome do cliente no banco")
    void deveFiltrarPorCliente() {
        FiltroPedido filtro = new FiltroPedido(null, "alfa", null);
        ResultadoPagina<PedidoDTO> pagina = repository.paginar(filtro, 0, 100, List.of());

        assertEquals(7L, pagina.total());
        for (PedidoDTO pedido : pagina.itens()) {
            assertEquals("Alfa Ltda", pedido.getClienteNome());
        }
    }

    @Test
    @DisplayName("filtra por status no banco")
    void deveFiltrarPorStatus() {
        FiltroPedido filtro = new FiltroPedido(null, null, PedidoStatus.ENTREGUE);
        ResultadoPagina<PedidoDTO> pagina = repository.paginar(filtro, 0, 100, List.of());

        assertEquals(4L, pagina.total());
        for (PedidoDTO pedido : pagina.itens()) {
            assertEquals(PedidoStatus.ENTREGUE, pedido.getStatus());
        }
    }

    @Test
    @DisplayName("ordena por valor decrescente")
    void deveOrdenarPorValor() {
        List<Ordenacao> ordenacoes = List.of(new Ordenacao("valorTotal", false));
        ResultadoPagina<PedidoDTO> pagina = repository.paginar(FiltroPedido.vazio(), 0, 10, ordenacoes);

        List<BigDecimal> valores = new ArrayList<>();
        for (PedidoDTO pedido : pagina.itens()) {
            valores.add(pedido.getValorTotal());
        }
        for (int i = 0; i < valores.size() - 1; i++) {
            assertTrue(valores.get(i).compareTo(valores.get(i + 1)) >= 0);
        }
    }

    @Test
    @DisplayName("ordena por cliente e valor (multi-coluna)")
    void deveOrdenarPorMultiplasColunas() {
        List<Ordenacao> ordenacoes = List.of(
                new Ordenacao("clienteNome", true),
                new Ordenacao("valorTotal", false));
        ResultadoPagina<PedidoDTO> pagina = repository.paginar(FiltroPedido.vazio(), 0, 100, ordenacoes);
        List<PedidoDTO> itens = pagina.itens();

        for (int i = 0; i < itens.size() - 1; i++) {
            PedidoDTO atual = itens.get(i);
            PedidoDTO proximo = itens.get(i + 1);
            int comparacaoCliente = atual.getClienteNome().compareTo(proximo.getClienteNome());
            assertTrue(comparacaoCliente <= 0);
            if (comparacaoCliente == 0) {
                assertTrue(atual.getValorTotal().compareTo(proximo.getValorTotal()) >= 0);
            }
        }
    }

    @Test
    @DisplayName("executa exatamente count + listagem, sem N+1")
    void deveExecutarDuasConsultas() {
        Statistics estatisticas = emf.unwrap(SessionFactory.class).getStatistics();
        estatisticas.clear();

        repository.paginar(FiltroPedido.vazio(), 0, 10, List.of());

        // Uma consulta para o count e uma para a página projetada.
        assertEquals(2L, estatisticas.getPrepareStatementCount());
    }
}
