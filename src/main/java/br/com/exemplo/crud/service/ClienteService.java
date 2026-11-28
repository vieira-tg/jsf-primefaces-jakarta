package br.com.exemplo.crud.service;

import br.com.exemplo.crud.dto.ClienteDTO;
import br.com.exemplo.crud.dto.ClienteForm;
import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.query.FiltroCliente;
import br.com.exemplo.crud.query.Ordenacao;
import br.com.exemplo.crud.query.ResultadoPagina;
import br.com.exemplo.crud.repository.ClienteRepository;
import br.com.exemplo.crud.repository.PedidoRepository;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Regras de negócio de clientes.
 *
 * <p>Transação declarativa no serviço; o bean de tela nunca abre transação. A lógica
 * usa passos explícitos e comentários inline, sem cadeias de streams.</p>
 */
@ApplicationScoped
@Transactional
public class ClienteService {

    @Inject
    private ClienteRepository clienteRepository;

    @Inject
    private PedidoRepository pedidoRepository;

    /**
     * Construtor exigido pelo CDI.
     */
    public ClienteService() {
        // Dependências injetadas pelo container.
    }

    /**
     * Construtor usado nos testes.
     *
     * @param clienteRepository repositório de clientes
     * @param pedidoRepository  repositório de pedidos
     */
    public ClienteService(ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * Lista uma página de clientes.
     *
     * @param filtro     filtros de coluna
     * @param primeiro   primeiro registro
     * @param tamanho    tamanho da página
     * @param ordenacoes ordenações
     * @return página projetada
     */
    public ResultadoPagina<ClienteDTO> paginar(FiltroCliente filtro, int primeiro, int tamanho,
                                               List<Ordenacao> ordenacoes) {
        return clienteRepository.paginar(filtro, primeiro, tamanho, ordenacoes);
    }

    /**
     * Carrega o formulário de edição.
     *
     * @param id identificador do cliente
     * @return formulário preenchido
     */
    public ClienteForm buscarForm(Long id) {
        // Carrega a entidade dentro da transação do serviço.
        Cliente cliente = clienteRepository.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("cliente.naoEncontrado"));

        // Converte entidade em DTO de formulário; a view nunca recebe a entidade.
        ClienteForm form = new ClienteForm();
        form.setId(cliente.getId());
        form.setVersion(cliente.getVersion());
        form.setNome(cliente.getNome());
        form.setTipoPessoa(cliente.getTipoPessoa());
        form.setDocumento(cliente.getDocumento());
        form.setEmail(cliente.getEmail());
        form.setTelefone(cliente.getTelefone());
        form.setCidade(cliente.getCidade());
        form.setUf(cliente.getUf());
        form.setDataCadastro(cliente.getDataCadastro());
        form.setAtivo(cliente.isAtivo());
        return form;
    }

    /**
     * Cria ou atualiza um cliente.
     *
     * @param form dados validados da tela
     */
    public void salvar(ClienteForm form) {
        // 1. Confere os invariantes que não podem depender apenas da tela.
        validar(form);
        // 2. Normaliza textos antes de gravar.
        normalizar(form);

        // 3. Recupera o documento sem máscara.
        String documento = form.getDocumento().getValor();

        // 4. Verifica unicidade do documento antes de inserir/atualizar.
        Optional<Cliente> porDocumento = clienteRepository.buscarPorDocumento(documento);

        if (form.getId() == null) {
            // 5a. Novo cliente: documento não pode existir.
            if (porDocumento.isPresent()) {
                throw new RegraNegocioException("cliente.documento.duplicado");
            }

            // 6a. Cria a entidade e aplica os campos do formulário.
            Cliente novo = new Cliente();
            aplicar(form, novo);

            // 7a. Persiste; o commit acontece ao final da transação do serviço.
            clienteRepository.persistir(novo);
            return;
        }

        // 5b. Edição: carrega a entidade gerenciada.
        Cliente existente = clienteRepository.buscarPorId(form.getId())
                .orElseThrow(() -> new RegraNegocioException("cliente.naoEncontrado"));

        // 6b. Controle otimista: a versão do formulário precisa ser a atual.
        if (form.getVersion() != null && existente.getVersion() != form.getVersion()) {
            throw new RegraNegocioException("cliente.versaoConflitante");
        }

        // 7b. Documento pode pertencer ao próprio cliente; se for de outro, é duplicado.
        if (porDocumento.isPresent() && !porDocumento.get().getId().equals(existente.getId())) {
            throw new RegraNegocioException("cliente.documento.duplicado");
        }

        // 8b. Aplica os campos na entidade gerenciada; o JPA detecta o dirty checking.
        aplicar(form, existente);
    }

    /**
     * Exclui um cliente que não tenha pedidos.
     *
     * @param id identificador do cliente
     */
    public void excluir(Long id) {
        // Carrega a entidade dentro da transação.
        Cliente cliente = clienteRepository.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("cliente.naoEncontrado"));

        // Regra: cliente com pedidos não pode ser excluído (preserva o histórico).
        long pedidos = pedidoRepository.contarPorCliente(id);
        if (pedidos > 0) {
            throw new RegraNegocioException("cliente.comPedidos");
        }

        // Remove somente depois de validar a regra.
        clienteRepository.remover(cliente);
    }

    /**
     * Conta clientes com os filtros informados.
     *
     * @param filtro filtros de coluna
     * @return total de clientes
     */
    public long contar(FiltroCliente filtro) {
        return clienteRepository.contar(filtro);
    }

    /**
     * Conta clientes para o dashboard.
     *
     * @return total de clientes
     */
    public long contarTodos() {
        return clienteRepository.contarTodos();
    }

    private void validar(ClienteForm form) {
        // Formulário nulo é erro de programação da camada web.
        if (form == null) {
            throw new RegraNegocioException("cliente.formulario.invalido");
        }

        // Tipo de pessoa é obrigatório para decidir a regra de documento.
        if (form.getTipoPessoa() == null) {
            throw new RegraNegocioException("cliente.tipoPessoa.obrigatorio");
        }

        // Documento é obrigatório.
        if (form.getDocumento() == null) {
            throw new RegraNegocioException("cliente.documento.obrigatorio");
        }

        // Recupera o valor normalizado do value object.
        String documento = form.getDocumento().getValor();

        // Valida o algoritmo de CPF/CNPJ.
        if (!CpfCnpjUtils.isValido(documento)) {
            throw new RegraNegocioException("cliente.documento.invalido");
        }

        // Confere se o tamanho corresponde ao tipo escolhido.
        if (documento.length() != form.getTipoPessoa().getTamanhoDocumento()) {
            throw new RegraNegocioException("cliente.documento.invalido");
        }

        // Nome não pode ser vazio.
        if (form.getNome() == null || form.getNome().trim().isEmpty()) {
            throw new RegraNegocioException("cliente.nome.obrigatorio");
        }

        // E-mail não pode ser vazio.
        if (form.getEmail() == null || form.getEmail().trim().isEmpty()) {
            throw new RegraNegocioException("cliente.email.obrigatorio");
        }

        // Cidade não pode ser vazia.
        if (form.getCidade() == null || form.getCidade().trim().isEmpty()) {
            throw new RegraNegocioException("cliente.cidade.obrigatoria");
        }

        // UF precisa ter exatamente duas letras.
        if (form.getUf() == null || !form.getUf().trim().matches("[A-Za-z]{2}")) {
            throw new RegraNegocioException("cliente.uf.invalida");
        }

        // Data de cadastro é obrigatória.
        if (form.getDataCadastro() == null) {
            throw new RegraNegocioException("cliente.dataCadastro.obrigatoria");
        }

        // Data futura não é permitida.
        if (form.getDataCadastro().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("cliente.dataCadastro.futura");
        }
    }

    private void normalizar(ClienteForm form) {
        // Remove espaços acidentais do nome.
        form.setNome(form.getNome().trim());

        // Normaliza o e-mail para minúsculas, mantendo o domínio informado.
        form.setEmail(form.getEmail().trim().toLowerCase(Locale.ROOT));

        // Telefone é opcional; normaliza apenas quando informado.
        if (form.getTelefone() != null) {
            form.setTelefone(form.getTelefone().trim());
        }

        // Cidade sem espaços nas pontas.
        form.setCidade(form.getCidade().trim());

        // UF sempre em maiúsculas.
        form.setUf(form.getUf().trim().toUpperCase(Locale.ROOT));
    }

    private void aplicar(ClienteForm form, Cliente cliente) {
        // Dados básicos.
        cliente.setNome(form.getNome());
        cliente.setTipoPessoa(form.getTipoPessoa());

        // O value object já está sem máscara.
        cliente.setDocumento(form.getDocumento());

        // Contato.
        cliente.setEmail(form.getEmail());
        cliente.setTelefone(form.getTelefone());

        // Localização.
        cliente.setCidade(form.getCidade());
        cliente.setUf(form.getUf());

        // Datas e situação.
        cliente.setDataCadastro(form.getDataCadastro());
        cliente.setAtivo(form.isAtivo());
    }
}
