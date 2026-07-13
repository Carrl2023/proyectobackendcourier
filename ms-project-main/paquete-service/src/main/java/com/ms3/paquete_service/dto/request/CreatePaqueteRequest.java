package com.ms3.paquete_service.dto.request;

import com.ms3.paquete_service.entity.SucursalEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class CreatePaqueteRequest {

    @NotBlank(message = "El código de rastreo es obligatorio")
    private String codigoRastreo;

    // Correcto para Microservicios: Se guarda solo la referencia del servicio externo
    @NotNull(message = "El ID del cliente remitente es obligatorio")
    private UUID clienteRemitenteId;

    @NotNull(message = "El ID del cliente destinatario es obligatorio")
    private UUID clienteDestinatarioId;

    @NotNull(message = "El peso es obligatorio")
    @Positive(message = "El peso debe ser un número positivo")
    private BigDecimal peso;

    @NotNull(message = "El valor declarado es obligatorio")
    @Positive(message = "El valor declarado debe ser un número positivo")
    private BigDecimal valorDeclarado;

    @NotNull(message = "La tarifa es obligatoria")
    @Positive(message = "La tarifa debe ser un número positivo")
    private BigDecimal tarifa;

    // Correcto: Recibe solo el ID, no la entidad completa
    @NotNull(message = "La sucursal de origen es obligatoria")
    private UUID sucursalOrigenId;

    // Correcto: Recibe solo el ID, no la entidad completa
    @NotNull(message = "La sucursal de destino es obligatoria")
    private UUID sucursalDestinoId;


    private String estadoActual;
}
