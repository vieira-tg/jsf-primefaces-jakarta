package br.com.exemplo.crud.web.exception;

import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerFactory;

/**
 * Fábrica registrada no {@code faces-config.xml} para instalar o handler global.
 */
@SuppressWarnings("deprecation")
public class AppExceptionHandlerFactory extends ExceptionHandlerFactory {

    public AppExceptionHandlerFactory() {
        // Construtor exigido pelo Faces.
    }

    public AppExceptionHandlerFactory(ExceptionHandlerFactory wrapped) {
        super(wrapped);
    }

    @Override
    public ExceptionHandler getExceptionHandler() {
        // Envolve o handler padrão sem substituir o comportamento original.
        return new AppExceptionHandler(getWrapped().getExceptionHandler());
    }
}
