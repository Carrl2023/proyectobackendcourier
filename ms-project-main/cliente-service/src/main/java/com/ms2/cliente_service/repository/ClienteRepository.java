package com.ms2.cliente_service.repository;

import com.ms2.cliente_service.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClienteRepository extends JpaRepository<ClienteEntity, UUID> {
    boolean existsByEmail(String email);
}
