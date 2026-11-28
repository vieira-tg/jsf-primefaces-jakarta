package br.com.exemplo.crud.dto;

import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.util.Formatos;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Projeção de leitura de cliente para a tabela lazy.
 *
 * <p>Não contém entidade nem coleção: a consulta seleciona somente as colunas
 * necessárias e o resultado já sai pronto para a view.</p>
 */
public class ClienteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String nome;
    private final TipoPessoa tipoPessoa;
    private final String documento;
    private final String email;
    private final String cidade;
    private final String uf;
    private final LocalDate dataCadastro;
    private final Boolean ativo;
    private final Long version;

    /**
     * Construtor usado pela expressão de construtor da Criteria API.
     */
    public ClienteDTO(Long id, String nome, TipoPessoa tipoPessoa, String documento,
                      String email, String cidade, String uf, LocalDate dataCadastro,
                      Boolean ativo, Long version) {
        this.id = id;
        this.nome = nome;
        this.tipoPessoa = tipoPessoa;
        this.documento = documento;
        this.email = email;
        this.cidade = cidade;
        this.uf = uf;
        this.dataCadastro = dataCadastro;
        this.ativo = ativo;
        this.version = version;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public TipoPessoa getTipoPessoa() {
        return tipoPessoa;
    }

    public String getDocumento() {
        return documento;
    }

    public String getEmail() {
        return email;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUf() {
        return uf;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public boolean isAtivo() {
        return Boolean.TRUE.equals(ativo);
    }

    public Long getVersion() {
        return version;
    }

    public String getDocumentoFormatado() {
        return Formatos.documento(documento);
    }

    public String getDataCadastroFormatada() {
        return Formatos.data(dataCadastro);
    }

    public String getTipoPessoaChave() {
        // A chave é resolvida no bundle de mensagens pela view.
        if (tipoPessoa == null) {
            return "";
        }
        return tipoPessoa.getChaveMensagem();
    }
}
