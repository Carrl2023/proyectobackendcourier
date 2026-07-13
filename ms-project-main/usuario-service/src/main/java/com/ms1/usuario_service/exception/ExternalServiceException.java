package com.ms1.usuario_service.exception;

public class ExternalServiceException extends RuntimeException{

    public ExternalServiceException(String message) {super(message); }

    public ExternalServiceException(String message, Exception ex) {
        super(message, ex);
    }
}

