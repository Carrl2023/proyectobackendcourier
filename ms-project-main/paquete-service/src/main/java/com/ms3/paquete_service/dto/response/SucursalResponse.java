package com.ms3.paquete_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SucursalResponse {

    private UUID id;
    private String nombre;

    private String direccion;

    private String departamento;
}
