package com.ms1.usuario_service.config;

import com.ms1.usuario_service.entity.Role;
import com.ms1.usuario_service.entity.RoleEntity;
import com.ms1.usuario_service.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        for(Role role: Role.values()) {
            RoleEntity roleEntity = roleRepository.findByRoleName(role.name()).orElse(null);
            if(roleEntity == null) {
                RoleEntity roleCreated = new RoleEntity();
                roleCreated.setRoleName(role.name());
                roleRepository.save(roleCreated);
                System.out.println("--> Rol creado en BD: " + role.name());
            }
        }

    }
}
