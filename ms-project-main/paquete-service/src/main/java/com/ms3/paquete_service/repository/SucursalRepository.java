package com.ms3.paquete_service.repository;

import com.ms3.paquete_service.entity.SucursalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SucursalRepository  extends JpaRepository<SucursalEntity, UUID> {
}
