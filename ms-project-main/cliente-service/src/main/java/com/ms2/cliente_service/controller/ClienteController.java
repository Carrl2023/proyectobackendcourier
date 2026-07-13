package com.ms2.cliente_service.controller;


import com.ms2.cliente_service.dto.response.ApiResponse;
import com.ms2.cliente_service.dto.response.ClientResponse;
import com.ms2.cliente_service.dto.request.CreateClientRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.ms2.cliente_service.service.ClienteService;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/cliente")
public class ClienteController {

    private final ClienteService clienteService;
    public ClienteController( ClienteService clienteService) {
        this.clienteService = clienteService;

    }

    @PostMapping
    public ResponseEntity<ApiResponse<ClientResponse>>create(@Valid @RequestBody CreateClientRequest request) {
        ClientResponse response = clienteService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Cliente Creado", response));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> findAll(){return ResponseEntity.ok(clienteService.findAll());}

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(clienteService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> update(@PathVariable UUID id, @Valid @RequestBody CreateClientRequest request) {
        return ResponseEntity.ok(clienteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        clienteService.delete(id);
        return ResponseEntity.noContent().build();
    }



}
