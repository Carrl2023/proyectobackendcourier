package com.ms1.usuario_service.service;

import com.ms1.usuario_service.dto.request.CreateUserRequest;
import com.ms1.usuario_service.dto.response.UserResponse;
import com.ms1.usuario_service.entity.RoleEntity;
import com.ms1.usuario_service.entity.UserEntity;
import com.ms1.usuario_service.exception.ResourceNotFoundException;
import com.ms1.usuario_service.repository.RoleRepository;
import com.ms1.usuario_service.repository.UserRepository;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service

public class UserService {

    private final UserRepository userRepository;
    private  final RoleRepository roleRepository;
   // private  final ModelMapperConfig usuarioMapper;
    private final ModelMapper modelMapper;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.modelMapper = modelMapper;
    }
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }


    public UserResponse findById(UUID id) {
        return toResponse(findEntityById(id)); // 5. Usar el mapper aquí
    }


    public UserResponse saveUsuario(CreateUserRequest request) {
         // de usuario create dto ---> Usuario entity
        UserEntity user = modelMapper.map(request, UserEntity.class);
        //modelMapper.map(request, user);
        //user.setUsername(request.getUsername());
        user.setPassword(new BCryptPasswordEncoder().encode(request.getPassword()));
       RoleEntity adminRole = roleRepository.findByRoleName("ADMIN")
          .orElseThrow(() -> new ResourceNotFoundException("Error: Rol no encontrado."));
       user.setRole(adminRole);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
         // de usuario entity a ---> Usuario response dto
        UserEntity usuarioGuardado = userRepository.save(user);

        return modelMapper.map(usuarioGuardado, UserResponse.class);
        //return usuarioResponse;

    }
    private UserEntity findEntityById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }


    public UserResponse update(UUID id, CreateUserRequest request) {
        UserEntity existing = findEntityById(id);
        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setUsername(request.getUsername());
        return toResponse(userRepository.save(existing));
    }
    public void delete(UUID id) {
        findEntityById(id);
        userRepository.deleteById(id);
    }
   private UserResponse toResponse(UserEntity user) {
      String roleName = user.getRole() != null ? user.getRole().getRoleName() : null;
      return new UserResponse(user.getId(),user.getName(),user.getEmail(), user.getUsername(), roleName);
   }



}
