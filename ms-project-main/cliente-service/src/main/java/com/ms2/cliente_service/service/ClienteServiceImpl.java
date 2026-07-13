package com.ms2.cliente_service.service;

import com.ms2.cliente_service.dto.response.ClientResponse;
import com.ms2.cliente_service.dto.request.CreateClientRequest;
import com.ms2.cliente_service.dto.response.ReniecResponse;
import com.ms2.cliente_service.entity.ClienteEntity;
import com.ms2.cliente_service.exception.BusinessConflictException;
import com.ms2.cliente_service.exception.ExternalServiceException;
import com.ms2.cliente_service.feignClient.ReniecClient;
import com.ms2.cliente_service.mapper.ClienteMapper;
import com.ms2.cliente_service.repository.ClienteRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteServiceImpl implements ClienteService{

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ReniecClient reniecClient;
    @Value("${api.token}")
    private String apiToken;

    public ClienteServiceImpl(ClienteRepository clienteRepository, ClienteMapper clienteMapper,ReniecClient reniecClient) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.reniecClient = reniecClient;
    }


    @Override
    @Transactional
    public ClientResponse create(CreateClientRequest request) {
        // 1. Extraer el email desde el request y validar duplicado de inmediato
        String email = request.email();
        if (clienteRepository.existsByEmail(request.email())) {
            throw new BusinessConflictException("El correo electrónico ya se encuentra registrado.");
        }

        String dni = request.dni();

        ReniecResponse response = new ReniecResponse();
        try {
            response = reniecClient.getPersonaInfo(dni, apiToken);
        }catch (Exception ex) {
            throw new ExternalServiceException(ex.getMessage(),ex);
        }

        var cliente = clienteMapper.toDomain(request);

        // Asignamos los campos directamente desde la respuesta de RENIEC
        if (response == null || response.getDocumentNumber() == null) {
            throw new ExternalServiceException("No se encontró información para el DNI: " + dni);
        }

        cliente.setDni(response.getDocumentNumber());
        cliente.setNombres(response.getFullName());
        var clienteGuardado = clienteRepository.save(cliente);


        return clienteMapper.toResponse(clienteGuardado);
    }
    @Override
    public List<ClientResponse> findAll() {
        return clienteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ClientResponse findById(UUID id) {
        return toResponse(findEntityById(id));
    }

    private ClienteEntity findEntityById(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente not found with id: " + id));
    }

    @Override
    public ClientResponse update(UUID id, CreateClientRequest request) {
        ClienteEntity existing = findEntityById(id);
        existing.setNombres(request.nombres());
        existing.setEmail(request.email());
        existing.setDni(request.dni());
        return toResponse(clienteRepository.save(existing));
    }
    @Override
    public void delete(UUID id) {
        findEntityById(id);
        clienteRepository.deleteById(id);
    }
    private ClientResponse toResponse(ClienteEntity cliente) {

        return new ClientResponse(
                cliente.getId(),
                cliente.getNombres(),
                cliente.getEmail(),
                cliente.getDni(),

                cliente.getCreatedAt()
        );
    }



}
