package com.nexus.erp.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Exceção de negócio da aplicação.
 * Mapeada automaticamente pelo GlobalExceptionHandler.
 */
public class AppException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public AppException(HttpStatus status, String codigo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.codigo = codigo;
    }

    // Atalhos para os casos mais comuns
    public static AppException naoEncontrado(String mensagem) {
        return new AppException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }

    public static AppException negocio(String codigo, String mensagem) {
        return new AppException(HttpStatus.UNPROCESSABLE_ENTITY, codigo, mensagem);
    }

    public static AppException naoAutorizado(String mensagem) {
        return new AppException(HttpStatus.FORBIDDEN, "NAO_AUTORIZADO", mensagem);
    }

    public HttpStatus getStatus() { return status; }
    public String getCodigo()     { return codigo; }
}
