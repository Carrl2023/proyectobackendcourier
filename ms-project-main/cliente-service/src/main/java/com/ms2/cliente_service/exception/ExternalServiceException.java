package com.ms2.cliente_service.exception;
// Excepción para Código 502
public class ExternalServiceException extends RuntimeException{

    public ExternalServiceException(String message) {super(message); }

    public ExternalServiceException(String message, Exception ex) {
        super(message, ex);
    }
}
