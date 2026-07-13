package com.ms3.paquete_service.dto.response;

import com.ms3.paquete_service.entity.SucursalEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor

    public class PaqueteResponse {

        private UUID id;

        private String codigoRastreo;

        private UUID clienteRemitenteId;

        private UUID clienteDestinatarioId;

        private BigDecimal peso;

        private BigDecimal valorDeclarado;

        private BigDecimal tarifa;


        private UUID sucursalOrigenId;

        private UUID sucursalDestinoId;

        private String estadoActual;

      }
