package br.com.exemplo.crud.dto;

import br.com.exemplo.crud.entity.Documento;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.validation.DocumentoValido;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Formulário de criação/edição de cliente.
 *
 * <p>É um DTO, não uma entidade: o serviço carrega a entidade, aplica os campos e
 * devolve apenas os dados necessários para a tela. As validações de apresentação e de
 * regra ficam declaradas aqui e também são conferidas no serviço.</p>
 */
@DocumentoValido
public class ClienteForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long version;

    @NotBlank(message = "{cliente.nome.obrigatorio}")
    @Size(max = 120, message = "{cliente.nome.tamanho}")
    private String nome;

    @NotNull(message = "{cliente.tipoPessoa.obrigatorio}")
    private TipoPessoa tipoPessoa;

    @NotNull(message = "{cliente.documento.obrigatorio}")
    private Documento documento;

    @NotBlank(message = "{cliente.email.obrigatorio}")
    @Email(message = "{cliente.email.invalido}")
    @Size(max = 160, message = "{cliente.email.tamanho}")
    private String email;

    @Size(max = 20, message = "{cliente.telefone.tamanho}")
    private String telefone;

    @NotBlank(message = "{cliente.cidade.obrigatoria}")
    @Size(max = 120, message = "{cliente.cidade.tamanho}")
    private String cidade;

    @NotBlank(message = "{cliente.uf.obrigatoria}")
    @Pattern(regexp = "[A-Z]{2}", message = "{cliente.uf.invalida}")
    private String uf;

    @NotNull(message = "{cliente.dataCadastro.obrigatoria}")
    @PastOrPresent(message = "{cliente.dataCadastro.futura}")
    private LocalDate dataCadastro;

    private boolean ativo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public TipoPessoa getTipoPessoa() {
        return tipoPessoa;
    }

    public void setTipoPessoa(TipoPessoa tipoPessoa) {
        this.tipoPessoa = tipoPessoa;
    }

    public Documento getDocumento() {
        return documento;
    }

    public void setDocumento(Documento documento) {
        this.documento = documento;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
