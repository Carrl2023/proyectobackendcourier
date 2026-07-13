package com.ms1.usuario_service.repository;

import com.ms1.usuario_service.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {

    Optional<RoleEntity> findByRoleName(String roleName);
   // Optional<RoleEntity> findByName(String name);


}
