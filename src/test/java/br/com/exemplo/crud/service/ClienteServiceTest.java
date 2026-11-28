package br.com.exemplo.crud.service;

import br.com.exemplo.crud.dto.ClienteForm;
import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.Documento;
import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.repository.ClienteRepository;
import br.com.exemplo.crud.repository.PedidoRepository;
import br.com.exemplo.crud.support.PostgresTestSupport;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Serviço de clientes (PostgreSQL real)")
class ClienteServiceTest extends PostgresTestSupport {

    private ClienteRepository clienteRepository;
    private PedidoRepository pedidoRepository;
    private ClienteService service;

    @BeforeEach
    void preparar() {
        clienteRepository = new ClienteRepository(em);
        pedidoRepository = new PedidoRepository(em);
        service = new ClienteService(clienteRepository, pedidoRepository);
    }

    @Test
    @DisplayName("cria, busca e atualiza um cliente")
    void deveCriarBuscarEAtualizar() {
        ClienteForm form = formulario(1001);
        service.salvar(form);
        em.flush();

        Cliente criado = clienteRepository.buscarPorDocumento(form.getDocumento().getValor()).orElseThrow();
        Long id = criado.getId();
        assertEquals("Cliente Teste 1001", criado.getNome());

        ClienteForm edicao = service.buscarForm(id);
        assertEquals(form.getDocumento().getValor(), edicao.getDocumento().getValor());
        edicao.setNome("Cliente Editado");
        service.salvar(edicao);
        em.flush();
        em.clear();

        Cliente atualizado = clienteRepository.buscarPorId(id).orElseThrow();
        assertEquals("Cliente Editado", atualizado.getNome());
    }

    @Test
    @DisplayName("rejeita documento duplicado")
    void deveRejeitarDocumentoDuplicado() {
        ClienteForm primeiro = formulario(1002);
        service.salvar(primeiro);
        em.flush();

        ClienteForm segundo = formulario(1003);
        segundo.setDocumento(primeiro.getDocumento());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.salvar(segundo));
        assertEquals("cliente.documento.duplicado", erro.getChaveMensagem());
    }

    @Test
    @DisplayName("rejeita edição com versão desatualizada")
    void deveRejeitarVersaoConflitante() {
        service.salvar(formulario(1004));
        em.flush();

        Cliente cliente = clienteRepository.buscarPorDocumento(formulario(1004).getDocumento().getValor()).orElseThrow();
        ClienteForm edicao = service.buscarForm(cliente.getId());
        edicao.setVersion(edicao.getVersion() + 1);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.salvar(edicao));
        assertEquals("cliente.versaoConflitante", erro.getChaveMensagem());
    }

    @Test
    @DisplayName("impede excluir cliente com pedidos")
    void deveImpedirExclusaoComPedidos() {
        service.salvar(formulario(1005));
        em.flush();

        Cliente cliente = clienteRepository.buscarPorDocumento(formulario(1005).getDocumento().getValor()).orElseThrow();
        criarPedido(cliente, "PED-TESTE-001", LocalDate.now(), BigDecimal.TEN, PedidoStatus.CONFIRMADO);
        em.flush();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.excluir(cliente.getId()));
        assertEquals("cliente.comPedidos", erro.getChaveMensagem());
    }

    @Test
    @DisplayName("exclui cliente sem pedidos")
    void deveExcluirSemPedidos() {
        service.salvar(formulario(1006));
        em.flush();

        Cliente cliente = clienteRepository.buscarPorDocumento(formulario(1006).getDocumento().getValor()).orElseThrow();
        Long id = cliente.getId();
        service.excluir(id);
        em.flush();

        assertTrue(clienteRepository.buscarPorId(id).isEmpty());
    }

    @Test
    @DisplayName("rejeita documento inválido e data futura")
    void deveRejeitarDadosInvalidos() {
        ClienteForm documentoInvalido = formulario(1007);
        documentoInvalido.setDocumento(new Documento("123"));
        RegraNegocioException erroDocumento = assertThrows(RegraNegocioException.class,
                () -> service.salvar(documentoInvalido));
        assertEquals("cliente.documento.invalido", erroDocumento.getChaveMensagem());

        ClienteForm dataFutura = formulario(1008);
        dataFutura.setDataCadastro(LocalDate.now().plusDays(1));
        RegraNegocioException erroData = assertThrows(RegraNegocioException.class,
                () -> service.salvar(dataFutura));
        assertEquals("cliente.dataCadastro.futura", erroData.getChaveMensagem());
    }

    @Test
    @DisplayName("aceita pessoa jurídica com CNPJ sintético")
    void deveAceitarPessoaJuridica() {
        ClienteForm form = formulario(1009);
        form.setTipoPessoa(TipoPessoa.JURIDICA);
        form.setDocumento(new Documento(CpfCnpjUtils.gerarCnpj(1009)));
        form.setNome("Empresa Teste 1009");

        service.salvar(form);
        em.flush();

        assertTrue(clienteRepository.buscarPorDocumento(form.getDocumento().getValor()).isPresent());
    }

    private ClienteForm formulario(int sequencial) {
        ClienteForm form = new ClienteForm();
        form.setNome("Cliente Teste " + sequencial);
        form.setTipoPessoa(TipoPessoa.FISICA);
        form.setDocumento(new Documento(CpfCnpjUtils.gerarCpf(sequencial)));
        form.setEmail("teste" + sequencial + "@exemplo.test");
        form.setTelefone("(11) 99999-0000");
        form.setCidade("São Paulo");
        form.setUf("sp");
        form.setDataCadastro(LocalDate.now().minusDays(1));
        form.setAtivo(true);
        return form;
    }
}
