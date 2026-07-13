package com.ms2.cliente_service.exception;
// Excepción para Código 409
public class BusinessConflictException extends RuntimeException {

    public BusinessConflictException(String message) { super(message); }
}
