package com.ms2.cliente_service.mapper;


import com.ms2.cliente_service.dto.response.ClientResponse;
import com.ms2.cliente_service.dto.request.CreateClientRequest;
import com.ms2.cliente_service.entity.ClienteEntity;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteEntity toDomain(CreateClientRequest request) {
      //  return new Cliente();
        ClienteEntity cliente = new ClienteEntity();
        // Asignación explícita mediante Setters
        cliente.setNombres(request.nombres());
        cliente.setEmail(request.email());
        cliente.setDni(request.dni());

        return cliente;
    }

    public ClientResponse toResponse(ClienteEntity cliente) {
        return new ClientResponse(
                cliente.getId(),
                cliente.getNombres(),
                cliente.getEmail(),
                cliente.getDni(),
                cliente.getCreatedAt()



        );
    }
}
