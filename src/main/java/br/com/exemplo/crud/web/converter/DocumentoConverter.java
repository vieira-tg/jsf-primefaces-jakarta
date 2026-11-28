package br.com.exemplo.crud.web.converter;

import br.com.exemplo.crud.entity.Documento;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

/**
 * Converter JSF de CPF/CNPJ.
 *
 * <p>Na entrada, remove a máscara e cria o value object; na saída, devolve o documento
 * formatado para o usuário.</p>
 */
@FacesConverter("documentoConverter")
public class DocumentoConverter implements Converter<Documento> {

    @Override
    public Documento getAsObject(FacesContext context, UIComponent component, String value) {
        // Campo vazio é tratado pelo required/BV, não pelo converter.
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        // Remove pontos, barras e traços antes de criar o value object.
        String digitos = CpfCnpjUtils.somenteDigitos(value);
        if (digitos.isEmpty()) {
            return null;
        }

        return new Documento(digitos);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Documento value) {
        // Valor nulo vira string vazia para o inputMask.
        if (value == null) {
            return "";
        }

        // Exibe CPF/CNPJ com a máscara tradicional.
        return value.getFormatado();
    }
}
