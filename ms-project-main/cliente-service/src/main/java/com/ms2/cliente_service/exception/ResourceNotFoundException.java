package com.ms2.cliente_service.exception;
// Excepción para Código 404
public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
