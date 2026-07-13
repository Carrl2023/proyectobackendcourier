package com.ms3.paquete_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;
@Entity
@Table(name = "sucursales")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SucursalEntity {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(length = 255)
    private String direccion;
    private String departamento;
}
