package com.ms1.usuario_service.controller;

import com.ms1.usuario_service.dto.request.CreateUserRequest;
import com.ms1.usuario_service.dto.response.ApiResponse;
import com.ms1.usuario_service.dto.response.UserResponse;
import com.ms1.usuario_service.entity.UserEntity;
import com.ms1.usuario_service.service.UserService;

//import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
//@RequiredArgsConstructor

public class UserController {


    private final UserService userService;

    public UserController(UserService userService) {

        this.userService = userService;
    }


    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody CreateUserRequest request) {
        userService.saveUsuario(request);
        String username = request.getUsername();
       // String token = jwtService.generateToken(username, getUserRole(username));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Usuario registrado con éxito", null));
    }


    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.findById(id));
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable UUID id, @Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(userService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
