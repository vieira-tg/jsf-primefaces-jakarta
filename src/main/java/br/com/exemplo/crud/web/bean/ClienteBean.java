package br.com.exemplo.crud.web.bean;

import br.com.exemplo.crud.dto.ClienteDTO;
import br.com.exemplo.crud.dto.ClienteForm;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.service.ClienteService;
import br.com.exemplo.crud.service.RegraNegocioException;
import br.com.exemplo.crud.web.lazy.ClienteLazyDataModel;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.primefaces.PrimeFaces;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * Bean da tela de clientes.
 *
 * <p>O estado do formulário, do diálogo e do lazy model vive no escopo da view. Cada
 * requisição AJAX da mesma tela reaproveita esse estado; ao navegar, o bean é
 * descartado.</p>
 */
@Named("clienteBean")
@ViewScoped
public class ClienteBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final List<String> UFS = List.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO",
            "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI",
            "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    @Inject
    private ClienteService clienteService;

    private ClienteLazyDataModel clientes;
    private ClienteForm form;
    private TipoPessoa filtroTipo;
    private Boolean filtroAtivo;

    /**
     * Inicializa o lazy model e o formulário vazio.
     */
    @PostConstruct
    public void iniciar() {
        // O model é criado uma vez por view e reutilizado nos AJAX.
        clientes = new ClienteLazyDataModel(clienteService);
        form = novoFormulario();
    }

    /**
     * Abre o diálogo para um novo cliente.
     */
    public void novo() {
        // Zera o formulário e mantém os valores padrão.
        form = novoFormulario();

        // A atualização do diálogo e o show acontecem na mesma resposta AJAX.
        PrimeFaces.current().executeScript("PF('dlgCliente').show()");
    }

    /**
     * Carrega o cliente no diálogo de edição.
     *
     * @param id identificador do cliente
     */
    public void editar(Long id) {
        try {
            // O serviço devolve um DTO de formulário, não a entidade.
            form = clienteService.buscarForm(id);
            PrimeFaces.current().executeScript("PF('dlgCliente').show()");
        } catch (RegraNegocioException e) {
            // Erro de regra vira mensagem global; o diálogo não abre.
            adicionarMensagem(e.getChaveMensagem(), FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Salva o cliente e atualiza a tabela.
     */
    public void salvar() {
        try {
            // O serviço valida, normaliza e grava em uma transação.
            clienteService.salvar(form);

            // Feedback para o usuário.
            adicionarMensagem("cliente.salvo", FacesMessage.SEVERITY_INFO);

            // Prepara um novo formulário para a próxima abertura.
            form = novoFormulario();

            // Fecha o diálogo somente após o sucesso.
            PrimeFaces.current().executeScript("PF('dlgCliente').hide()");
        } catch (RegraNegocioException e) {
            // Mantém o diálogo aberto para correção.
            adicionarMensagem(e.getChaveMensagem(), FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Exclui o cliente selecionado na linha.
     *
     * @param cliente DTO da linha
     */
    public void excluir(ClienteDTO cliente) {
        if (cliente == null || cliente.getId() == null) {
            return;
        }

        try {
            // A regra de negócio impede excluir cliente com pedidos.
            clienteService.excluir(cliente.getId());
            adicionarMensagem("cliente.excluido", FacesMessage.SEVERITY_INFO);
        } catch (RegraNegocioException e) {
            adicionarMensagem(e.getChaveMensagem(), FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Limpa o documento quando o tipo de pessoa muda e o tamanho fica incompatível.
     */
    public void aoAlterarTipo() {
        if (form == null || form.getTipoPessoa() == null || form.getDocumento() == null) {
            return;
        }

        // CPF tem 11 dígitos; CNPJ tem 14. Ao trocar o tipo, evita máscara inválida.
        int tamanhoAtual = form.getDocumento().getValor().length();
        if (tamanhoAtual != form.getTipoPessoa().getTamanhoDocumento()) {
            form.setDocumento(null);
        }
    }

    public ClienteLazyDataModel getClientes() {
        return clientes;
    }

    public ClienteForm getForm() {
        return form;
    }

    public List<TipoPessoa> getTiposPessoa() {
        return List.of(TipoPessoa.values());
    }

    public List<String> getUfs() {
        return UFS;
    }

    public TipoPessoa getFiltroTipo() {
        return filtroTipo;
    }

    public void setFiltroTipo(TipoPessoa filtroTipo) {
        this.filtroTipo = filtroTipo;
    }

    public Boolean getFiltroAtivo() {
        return filtroAtivo;
    }

    public void setFiltroAtivo(Boolean filtroAtivo) {
        this.filtroAtivo = filtroAtivo;
    }

    /**
     * Máscara do documento conforme o tipo selecionado.
     *
     * @return máscara de CPF ou CNPJ
     */
    public String getMascaraDocumento() {
        // O formulário é sempre inicializado no @PostConstruct.
        if (form != null && form.getTipoPessoa() == TipoPessoa.JURIDICA) {
            return "99.999.999/9999-99";
        }
        return "999.999.999-99";
    }

    private ClienteForm novoFormulario() {
        ClienteForm novo = new ClienteForm();
        novo.setTipoPessoa(TipoPessoa.FISICA);
        novo.setDataCadastro(LocalDate.now());
        novo.setUf("SP");
        novo.setAtivo(true);
        return novo;
    }

    private void adicionarMensagem(String chave, FacesMessage.Severity severidade) {
        FacesContext contexto = FacesContext.getCurrentInstance();
        String texto = contexto.getApplication().getResourceBundle(contexto, "msg").getString(chave);

        // Mensagem global; o p:growl da página é atualizado pelo AJAX.
        contexto.addMessage(null, new FacesMessage(severidade, texto, null));
    }
}
