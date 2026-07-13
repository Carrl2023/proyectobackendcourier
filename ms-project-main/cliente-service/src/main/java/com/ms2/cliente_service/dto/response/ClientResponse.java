package com.ms2.cliente_service.dto.response;


import java.time.LocalDateTime;
import java.util.UUID;

public record ClientResponse(
        UUID id,
        String nombres,


        String email,

        String dni,
        LocalDateTime createdAt


) {
}
