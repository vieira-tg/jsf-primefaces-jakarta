package br.com.exemplo.crud.entity;

import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Documento fiscal fictício (CPF ou CNPJ) armazenado apenas com dígitos.
 *
 * <p>A formatação é feita sob demanda e o valor é imutável para o restante da
 * aplicação, evitando máscaras gravadas no banco.</p>
 */
@Embeddable
public class Documento implements Serializable {

    private static final long serialVersionUID = 1L;

    private String valor;

    /**
     * Construtor exigido pelo JPA.
     */
    protected Documento() {
        // Uso exclusivo do provider de persistência.
    }

    /**
     * Cria um documento normalizando a entrada para somente dígitos.
     *
     * @param valor CPF/CNPJ com ou sem máscara
     */
    public Documento(String valor) {
        this.valor = CpfCnpjUtils.somenteDigitos(valor);
    }

    public String getValor() {
        return valor;
    }

    /**
     * Versão formatada para exibição.
     *
     * @return CPF/CNPJ mascarado
     */
    public String getFormatado() {
        return CpfCnpjUtils.formatar(valor);
    }

    @Override
    public String toString() {
        return getFormatado();
    }

    @Override
    public boolean equals(Object outro) {
        // Igualdade por valor; o documento não tem identidade própria.
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Documento documento)) {
            return false;
        }
        return Objects.equals(valor, documento.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }
}
