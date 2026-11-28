package br.com.exemplo.crud.repository;

import br.com.exemplo.crud.dto.ClienteDTO;
import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.query.FiltroCliente;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.support.PostgresTestSupport;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Repositório de clientes (PostgreSQL real)")
class ClienteRepositoryTest extends PostgresTestSupport {

    private ClienteRepository repository;

    @BeforeEach
    void criarCenario() {
        repository = new ClienteRepository(em);

        // Cria 25 clientes com nome, cidade, UF, tipo e situação previsíveis.
        for (int i = 1; i <= 25; i++) {
            String nome;
            if (i <= 10) {
                nome = String.format("Alfa %02d", i);
            } else if (i <= 20) {
                nome = String.format("Beta %02d", i);
            } else {
                nome = String.format("Gama %02d", i);
            }

            int grupo = i % 3;
            String cidade = grupo == 0 ? "Campinas" : grupo == 1 ? "São Paulo" : "Curitiba";
            String uf = grupo == 2 ? "PR" : "SP";
            TipoPessoa tipo = i % 5 == 0 ? TipoPessoa.JURIDICA : TipoPessoa.FISICA;
            boolean ativo = i % 4 != 0;
            LocalDate data = LocalDate.of(2024, 1, 1).plusDays(i);

            criarCliente(i, nome, cidade, uf, tipo, ativo, data);
        }

        flushELimpar();
    }

    @Test
    @DisplayName("pagina sem carregar a lista inteira")
    void devePaginar() {
        ResultadoPagina<ClienteDTO> pagina = repository.paginar(FiltroCliente.vazio(), 0, 10, List.of());

        assertEquals(25L, pagina.total());
        assertEquals(10, pagina.itens().size());
    }

    @Test
    @DisplayName("aplica filtro por nome no banco")
    void deveFiltrarPorNome() {
        FiltroCliente filtro = new FiltroCliente("alfa", null, null, null, null, null, null);
        ResultadoPagina<ClienteDTO> pagina = repository.paginar(filtro, 0, 100, List.of());

        assertEquals(10L, pagina.total());
        assertEquals(10, pagina.itens().size());
        for (ClienteDTO cliente : pagina.itens()) {
            // O filtro é case-insensitive e aplicado no SQL.
            assertTrue(cliente.getNome().startsWith("Alfa"));
        }
    }

    @Test
    @DisplayName("combina cidade, UF e situação no count e na listagem")
    void deveCombinarFiltros() {
        FiltroCliente filtro = new FiltroCliente(null, null, "Campinas", "SP", null, null, true);
        ResultadoPagina<ClienteDTO> pagina = repository.paginar(filtro, 0, 100, List.of());

        // Campinas tem 8 clientes; 12 e 24 estão inativos, restando 6 ativos.
        assertEquals(6L, pagina.total());
        assertEquals(6, pagina.itens().size());
        for (ClienteDTO cliente : pagina.itens()) {
            assertEquals("Campinas", cliente.getCidade());
            assertEquals("SP", cliente.getUf());
            assertTrue(cliente.isAtivo());
        }
    }

    @Test
    @DisplayName("filtra por documento mesmo com máscara")
    void deveFiltrarPorDocumentoMascarado() {
        String documento = CpfCnpjUtils.gerarCpf(6);
        String mascarado = CpfCnpjUtils.formatar(documento);

        FiltroCliente filtro = new FiltroCliente(null, mascarado, null, null, null, null, null);
        ResultadoPagina<ClienteDTO> pagina = repository.paginar(filtro, 0, 100, List.of());

        assertEquals(1L, pagina.total());
        assertEquals(mascarado, pagina.itens().get(0).getDocumentoFormatado());
    }

    @Test
    @DisplayName("retorna página vazia quando o filtro não encontra nada")
    void deveRetornarVazioSemResultado() {
        FiltroCliente filtro = new FiltroCliente("inexistente", null, null, null, null, null, null);
        ResultadoPagina<ClienteDTO> pagina = repository.paginar(filtro, 0, 10, List.of());

        assertEquals(0L, pagina.total());
        assertTrue(pagina.itens().isEmpty());
    }

    @Test
    @DisplayName("ordena por múltiplas colunas no banco")
    void deveOrdenarPorMultiplasColunas() {
        List<Ordenacao> ordenacoes = List.of(
                new Ordenacao("cidade", true),
                new Ordenacao("nome", false));

        ResultadoPagina<ClienteDTO> pagina = repository.paginar(FiltroCliente.vazio(), 0, 100, ordenacoes);
        List<ClienteDTO> itens = pagina.itens();

        // Verifica cidade ASC e, no empate, nome DESC.
        for (int i = 0; i < itens.size() - 1; i++) {
            ClienteDTO atual = itens.get(i);
            ClienteDTO proximo = itens.get(i + 1);
            int comparacaoCidade = atual.getCidade().compareTo(proximo.getCidade());
            assertTrue(comparacaoCidade <= 0, "Cidade fora de ordem: " + atual.getCidade() + " / " + proximo.getCidade());
            if (comparacaoCidade == 0) {
                assertTrue(atual.getNome().compareTo(proximo.getNome()) >= 0,
                        "Nome fora de ordem no empate: " + atual.getNome() + " / " + proximo.getNome());
            }
        }
    }

    @Test
    @DisplayName("não repete registros entre páginas")
    void devePaginarSemSobreposicao() {
        ResultadoPagina<ClienteDTO> primeira = repository.paginar(FiltroCliente.vazio(), 0, 10, List.of());
        ResultadoPagina<ClienteDTO> segunda = repository.paginar(FiltroCliente.vazio(), 10, 10, List.of());

        Set<Long> ids = new HashSet<>();
        for (ClienteDTO cliente : primeira.itens()) {
            ids.add(cliente.getId());
        }
        for (ClienteDTO cliente : segunda.itens()) {
            // Nenhum id da segunda página pode estar na primeira.
            assertTrue(ids.add(cliente.getId()), "Registro repetido entre páginas: " + cliente.getId());
        }
        assertEquals(25L, primeira.total());
        assertEquals(25L, segunda.total());
    }

    @Test
    @DisplayName("normaliza tamanho de página inválido")
    void deveNormalizarTamanhoDaPagina() {
        ResultadoPagina<ClienteDTO> pagina = repository.paginar(FiltroCliente.vazio(), -10, 0, List.of());

        // Primeiro índice vira 0 e tamanho vira 1.
        assertEquals(1, pagina.itens().size());
        assertEquals(25L, pagina.total());
    }

    @Test
    @DisplayName("busca cliente por documento e por id")
    void deveBuscarPorDocumentoEId() {
        String documento = CpfCnpjUtils.gerarCpf(6);
        Cliente cliente = repository.buscarPorDocumento(documento).orElseThrow();

        assertTrue(repository.buscarPorId(cliente.getId()).isPresent());
        assertFalse(repository.buscarPorDocumento("00000000000").isPresent());
    }
}
