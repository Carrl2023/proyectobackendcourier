package com.ms3.paquete_service.service;

import com.ms3.paquete_service.dto.request.CreatePaqueteRequest;
import com.ms3.paquete_service.dto.request.CreateSucursalRequest;
import com.ms3.paquete_service.dto.response.PaqueteResponse;
import com.ms3.paquete_service.dto.response.SucursalResponse;
import com.ms3.paquete_service.entity.PaqueteEntity;
import com.ms3.paquete_service.entity.SucursalEntity;
import com.ms3.paquete_service.exception.ResourceNotFoundException;
import com.ms3.paquete_service.repository.PaqueteRepository;
import com.ms3.paquete_service.repository.SucursalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaqueteService {

    private final PaqueteRepository paqueteRepository;
    private final SucursalRepository sucursalRepository;
    public PaqueteService(PaqueteRepository paqueteRepository, SucursalRepository sucursalRepository) {
        this.paqueteRepository = paqueteRepository;
        this.sucursalRepository = sucursalRepository;
    }
    @Transactional
    public SucursalResponse  crearSucursal(CreateSucursalRequest request) {

        SucursalEntity sucursalEntity = new SucursalEntity();
        sucursalEntity.setNombre(request.getNombre());
        sucursalEntity.setDireccion(request.getDireccion());
        sucursalEntity.setDepartamento(request.getDepartamento());


        // 2. Guardar en la base de datos
        SucursalEntity nuevaSucursal = sucursalRepository.save(sucursalEntity);

        // 3. Convertir la Entidad guardada al DTO de salida (SucursalResponse)
        SucursalResponse response = new SucursalResponse();
         response.setId(nuevaSucursal.getId());
         response.setNombre(nuevaSucursal.getNombre());
         response.setDireccion(nuevaSucursal.getDireccion());
         response.setDepartamento(nuevaSucursal.getDepartamento());
        // .setea los atributos que devuelva tu SucursalResponse

        return response;

    }
    @Transactional(readOnly = true)
    public List<SucursalResponse> listarTodasLasSucursales() {

        List<SucursalEntity> entidades = sucursalRepository.findAll();

        // Convierte cada SucursalEntity en un SucursalResponse (DTO)
        return entidades.stream().map(entidad -> {
            SucursalResponse response = new SucursalResponse();
            response.setId(entidad.getId());
            response.setNombre(entidad.getNombre());
            response.setDireccion(entidad.getDireccion());
            response.setDepartamento(entidad.getDepartamento());
            return response;
        }).collect(java.util.stream.Collectors.toList());
    }
    @Transactional
    public void eliminarSucursal(UUID id) {
        // Verifica si la sucursal
        if (!sucursalRepository.existsById(id)) {
            throw new ResourceNotFoundException("La sucursal con el ID proporcionado no existe.");
        }
        sucursalRepository.deleteById(id);
    }
    @Transactional
    public PaqueteResponse registrarPaquete(CreatePaqueteRequest request) {

        // 1. Buscamos las sucursales usando los IDs planos del DTO de entrada
        SucursalEntity origen = sucursalRepository.findById(request.getSucursalOrigenId())
                .orElseThrow(() -> new ResourceNotFoundException("La sucursal de origen no existe."));
        SucursalEntity destino = sucursalRepository.findById(request.getSucursalDestinoId())
                .orElseThrow(() -> new ResourceNotFoundException("La sucursal de destino no existe."));
        // 2. guardar en la base de datos
        PaqueteEntity paquete = new PaqueteEntity();
        paquete.setCodigoRastreo(request.getCodigoRastreo());
        paquete.setClienteRemitenteId(request.getClienteRemitenteId());
        paquete.setClienteDestinatarioId(request.getClienteDestinatarioId());
        paquete.setPeso(request.getPeso());
        paquete.setValorDeclarado(request.getValorDeclarado());
        paquete.setTarifa(request.getTarifa());
        // Asignamos los sucursales
        paquete.setSucursalOrigen(origen);
        paquete.setSucursalDestino(destino);
        // Forzamos el estado inicial de negocio
        paquete.setEstadoActual(request.getEstadoActual() != null ? request.getEstadoActual() : "REGISTRADO");

        // 3. Guardamos
        PaqueteEntity paqueteGuardado = paqueteRepository.save(paquete);

        PaqueteResponse response = new PaqueteResponse();
        response.setId(paqueteGuardado.getId());
        response.setCodigoRastreo(paqueteGuardado.getCodigoRastreo());
        response.setClienteRemitenteId(paqueteGuardado.getClienteRemitenteId());
        response.setClienteDestinatarioId(paqueteGuardado.getClienteDestinatarioId());
        response.setPeso(paqueteGuardado.getPeso());
        response.setValorDeclarado(paqueteGuardado.getValorDeclarado());
        response.setTarifa(paqueteGuardado.getTarifa());
        response.setEstadoActual(paqueteGuardado.getEstadoActual());

        if (paqueteGuardado.getSucursalOrigen() != null) {
            response.setSucursalOrigenId(paqueteGuardado.getSucursalOrigen().getId());
        }
        if (paqueteGuardado.getSucursalDestino() != null) {
            response.setSucursalDestinoId(paqueteGuardado.getSucursalDestino().getId());
        }
        return response;
    }



    @Transactional(readOnly = true)
    public List<PaqueteResponse> listarTodosLosPaquetes() {
        // 1. Buscamos todas las entidades guardadas en la base de datos
        List<PaqueteEntity> entidades = paqueteRepository.findAll();

        // 2. Convertimos y mapeamos cada entidad al DTO de salida PaqueteResponse
        return entidades.stream().map(paquete -> {
            PaqueteResponse response = new PaqueteResponse();
            response.setId(paquete.getId());
            response.setCodigoRastreo(paquete.getCodigoRastreo());
            response.setClienteRemitenteId(paquete.getClienteRemitenteId());
            response.setClienteDestinatarioId(paquete.getClienteDestinatarioId());
            response.setPeso(paquete.getPeso());
            response.setValorDeclarado(paquete.getValorDeclarado());
            response.setTarifa(paquete.getTarifa());
            response.setEstadoActual(paquete.getEstadoActual());

            // Evaluamos las sucursales para evitar un NullPointerException
            if (paquete.getSucursalOrigen() != null) {
                response.setSucursalOrigenId(paquete.getSucursalOrigen().getId());
            }
            if (paquete.getSucursalDestino() != null) {
                response.setSucursalDestinoId(paquete.getSucursalDestino().getId());
            }

            return response;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaqueteResponse> listarPorSucursalYEstado(UUID sucursalId, String estado) {
        // 1. Llama al repositorio para obtener la lista de entidades
        return paqueteRepository.buscarPorSucursalYEstado(sucursalId, estado)
                .stream()
                .map(paquete -> {
                    // 2.  Entidad a DTO de salida
                    PaqueteResponse response = new PaqueteResponse();
                    response.setId(paquete.getId());
                    response.setCodigoRastreo(paquete.getCodigoRastreo());
                    response.setClienteRemitenteId(paquete.getClienteRemitenteId());
                    response.setClienteDestinatarioId(paquete.getClienteDestinatarioId());
                    response.setPeso(paquete.getPeso());
                    response.setValorDeclarado(paquete.getValorDeclarado());
                    response.setTarifa(paquete.getTarifa());
                    response.setEstadoActual(paquete.getEstadoActual());


                    if (paquete.getSucursalOrigen() != null) {
                        response.setSucursalOrigenId(paquete.getSucursalOrigen().getId());
                    }
                    if (paquete.getSucursalDestino() != null) {
                        response.setSucursalDestinoId(paquete.getSucursalDestino().getId());
                    }

                    return response;
                })
                .collect(Collectors.toList());
    }
    //Eliminar paquete
    @Transactional
    public void eliminarPaquete(UUID id) {

        if (!paqueteRepository.existsById(id)) {
            throw new ResourceNotFoundException("El paquete  proporcionado no existe.");
        }

        paqueteRepository.deleteById(id);
    }

   //Actualizar paquete
    @Transactional
    public PaqueteResponse actualizarPaquete(UUID id, CreatePaqueteRequest request) {
        // 1. Verificar si el paquete existe en la BD
        PaqueteEntity paquete = paqueteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El paquete con el ID proporcionado no existe."));

        // 2. Validar y buscar las nuevas sucursales asignadas
        SucursalEntity origen = sucursalRepository.findById(request.getSucursalOrigenId())
                .orElseThrow(() -> new ResourceNotFoundException("La sucursal de origen no existe."));
        SucursalEntity destino = sucursalRepository.findById(request.getSucursalDestinoId())
                .orElseThrow(() -> new ResourceNotFoundException("La sucursal de destino no existe."));

        // 3. Modificar los valores de la entidad con los datos del Request
        paquete.setCodigoRastreo(request.getCodigoRastreo());
        paquete.setClienteRemitenteId(request.getClienteRemitenteId());
        paquete.setClienteDestinatarioId(request.getClienteDestinatarioId());
        paquete.setPeso(request.getPeso());
        paquete.setValorDeclarado(request.getValorDeclarado());
        paquete.setTarifa(request.getTarifa());
        paquete.setSucursalOrigen(origen);
        paquete.setSucursalDestino(destino);



        if (request.getEstadoActual() != null && !request.getEstadoActual().isBlank()) {
            paquete.setEstadoActual(request.getEstadoActual().toUpperCase());
        }

        // 4. Guardar los cambios en la base de datos
        PaqueteEntity paqueteModificado = paqueteRepository.save(paquete);

        // 5. Mapear y retornar la respuesta en el DTO de salida
        PaqueteResponse response = new PaqueteResponse();
        response.setId(paqueteModificado.getId());
        response.setCodigoRastreo(paqueteModificado.getCodigoRastreo());
        response.setClienteRemitenteId(paqueteModificado.getClienteRemitenteId());
        response.setClienteDestinatarioId(paqueteModificado.getClienteDestinatarioId());
        response.setPeso(paqueteModificado.getPeso());
        response.setValorDeclarado(paqueteModificado.getValorDeclarado());
        response.setTarifa(paqueteModificado.getTarifa());
        response.setEstadoActual(paqueteModificado.getEstadoActual());
        response.setSucursalOrigenId(paqueteModificado.getSucursalOrigen().getId());
        response.setSucursalDestinoId(paqueteModificado.getSucursalDestino().getId());

        return response;
    }

}
