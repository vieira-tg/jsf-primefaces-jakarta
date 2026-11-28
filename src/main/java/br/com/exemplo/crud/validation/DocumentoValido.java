package br.com.exemplo.crud.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Valida se o documento do formulário é um CPF/CNPJ sintético válido e compatível com
 * o tipo de pessoa selecionado.
 */
@Documented
@Constraint(validatedBy = DocumentoValidoValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DocumentoValido {

    String message() default "{cliente.documento.invalido}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
