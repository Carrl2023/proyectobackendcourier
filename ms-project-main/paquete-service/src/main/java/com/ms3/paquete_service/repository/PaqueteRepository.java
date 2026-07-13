package com.ms3.paquete_service.repository;

import com.ms3.paquete_service.entity.PaqueteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PaqueteRepository extends JpaRepository<PaqueteEntity, UUID> {


    @Query("SELECT p FROM PaqueteEntity p " +
            "WHERE (p.sucursalOrigen.id = :sucursalId OR p.sucursalDestino.id = :sucursalId) " +
            "AND (:estado IS NULL OR p.estadoActual = :estado)")
    List<PaqueteEntity> buscarPorSucursalYEstado(
            @Param("sucursalId") UUID sucursalId,
            @Param("estado") String estado
    );
}
