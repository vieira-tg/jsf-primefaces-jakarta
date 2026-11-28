package br.com.exemplo.crud.validation;

import br.com.exemplo.crud.dto.ClienteForm;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementação da constraint de documento.
 *
 * <p>Além dos dígitos verificadores, confere se o tamanho do documento corresponde ao
 * tipo de pessoa escolhido. O erro é associado ao campo {@code documento} para ser
 * exibido no formulário.</p>
 */
public class DocumentoValidoValidator implements ConstraintValidator<DocumentoValido, ClienteForm> {

    @Override
    public boolean isValid(ClienteForm form, ConstraintValidatorContext context) {
        // Formulário nulo ou campos ainda ausentes: as constraints de @NotNull cuidam.
        if (form == null || form.getTipoPessoa() == null || form.getDocumento() == null) {
            return true;
        }

        // Recupera somente os dígitos já normalizados pelo value object.
        String valor = form.getDocumento().getValor();

        // Valida o algoritmo de CPF/CNPJ.
        boolean algoritmoValido = CpfCnpjUtils.isValido(valor);

        // Confere se o tamanho é coerente com FISICA (11) ou JURIDICA (14).
        boolean tamanhoValido = valor.length() == form.getTipoPessoa().getTamanhoDocumento();

        // Documento válido e compatível encerra a validação com sucesso.
        if (algoritmoValido && tamanhoValido) {
            return true;
        }

        // Remove a violação padrão e associa a mensagem ao campo documento.
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("documento")
                .addConstraintViolation();
        return false;
    }
}
