package com.ms2.cliente_service.service;

import com.ms2.cliente_service.dto.response.ClientResponse;
import com.ms2.cliente_service.dto.request.CreateClientRequest;

import java.util.List;
import java.util.UUID;

public interface ClienteService {

    ClientResponse create(CreateClientRequest request);
    List<ClientResponse> findAll();
    ClientResponse findById(UUID id);
    ClientResponse update(UUID id, CreateClientRequest request);
    void delete(UUID id);
}
