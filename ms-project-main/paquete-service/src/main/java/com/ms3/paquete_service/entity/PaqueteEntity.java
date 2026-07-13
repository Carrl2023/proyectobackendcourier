package com.ms3.paquete_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
@Entity
@Table(name = "paquetes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaqueteEntity {
    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    @Column(name = "codigo_rastreo", unique = true, nullable = false, length = 50)
    private String codigoRastreo;

    // Correcto para Microservicios: Se guarda solo la referencia del servicio externo
    @Column(name = "cliente_remitente_id", nullable = false)
    private UUID clienteRemitenteId;

    @Column(name = "cliente_destinatario_id", nullable = false)
    private UUID clienteDestinatarioId;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal peso;

    @Column(name = "valor_declarado", precision = 10, scale = 2)
    private BigDecimal valorDeclarado;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal tarifa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_origen_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sucursal_origen"))
    private SucursalEntity sucursalOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_destino_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sucursal_destino"))
    private SucursalEntity sucursalDestino;

    @Column(name = "estado_actual", nullable = false, length = 30)
    private String estadoActual;

}
