package com.ms1.usuario_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class RoleEntity {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    private UUID id;
    private String roleName;
}
