package br.com.exemplo.crud.web.validator;

import br.com.exemplo.crud.entity.Documento;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

/**
 * Validador JSF do algoritmo de CPF/CNPJ.
 *
 * <p>A coerência entre o documento e o tipo de pessoa é feita também por Bean
 * Validation na classe {@code ClienteForm}. Aqui o objetivo é dar feedback imediato no
 * campo, antes de chegar ao serviço.</p>
 */
@FacesValidator("documentoValidator")
public class DocumentoValidator implements Validator<Object> {

    @Override
    public void validate(FacesContext context, UIComponent component, Object value) {
        // Campo vazio é responsabilidade do required/BV.
        if (value == null) {
            return;
        }

        // O converter entrega um Documento; por segurança, aceitamos texto também.
        String digitos;
        if (value instanceof Documento documento) {
            digitos = documento.getValor();
        } else {
            digitos = CpfCnpjUtils.somenteDigitos(value.toString());
        }

        // Valida o algoritmo oficial de CPF/CNPJ.
        if (!CpfCnpjUtils.isValido(digitos)) {
            String mensagem = context.getApplication()
                    .getResourceBundle(context, "msg")
                    .getString("cliente.documento.invalido");
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, mensagem, mensagem));
        }
    }
}
