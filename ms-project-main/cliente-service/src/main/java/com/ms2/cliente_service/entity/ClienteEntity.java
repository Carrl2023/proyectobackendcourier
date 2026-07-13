package com.ms2.cliente_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clientes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClienteEntity {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    private UUID id;
    private String nombres;
    private String email;
    private String dni;
    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ClienteEntity(String nombres, String email, String dni, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.nombres = nombres;
        this.email = email;
        this.dni = dni;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public ClienteEntity(@NotBlank(message = "Name is required") @Size(max = 120, message = "Name must be at most 120 characters") String nombres, @NotBlank(message = "DNI is required") @Size(min = 8, max = 8, message = "DNI must be exactly 8 characters") String dni, @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email) {
    }

    // Asigna la fecha automáticamente antes de insertar el registro en la BD
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Actualiza la fecha automáticamente antes de modificar el registro en la BD
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getNombres() {  return nombres;  }

    public String getEmail() { return email;  }

    public String getDni() { return dni;  }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
