package com.ms3.paquete_service.controller;

import com.ms3.paquete_service.dto.request.CreatePaqueteRequest;
import com.ms3.paquete_service.dto.request.CreateSucursalRequest;
import com.ms3.paquete_service.dto.response.ApiResponse;
import com.ms3.paquete_service.dto.response.PaqueteResponse;
import com.ms3.paquete_service.dto.response.SucursalResponse;
import com.ms3.paquete_service.entity.PaqueteEntity;
import com.ms3.paquete_service.exception.ResourceNotFoundException;
import com.ms3.paquete_service.service.PaqueteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/api")
public class PaqueteController {


    private final PaqueteService paqueteService;


    public PaqueteController(PaqueteService paqueteService) {
        this.paqueteService = paqueteService;
    }

    @PostMapping("/sucursales")
    public ResponseEntity<ApiResponse<SucursalResponse>> registrarSucursal(@Valid @RequestBody CreateSucursalRequest createSucursal) {
        SucursalResponse sucursalResponse = paqueteService.crearSucursal(createSucursal);
               return status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Sucursal Creado", sucursalResponse));

    }

    @GetMapping("/sucursales")
    public ResponseEntity<ApiResponse<List<SucursalResponse>>> listarSucursales() {
        List<SucursalResponse> sucursales = paqueteService.listarTodasLasSucursales();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Sucursales obtenidas con éxito", sucursales)
        );
    }

    @DeleteMapping("/sucursales/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarSucursal(@PathVariable UUID id) {
        paqueteService.eliminarSucursal(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Sucursal eliminada correctamente", null)
        );
    }

    @PostMapping("/paquetes")
    public ResponseEntity<ApiResponse<PaqueteResponse>> registrarPaquete(@Valid @RequestBody CreatePaqueteRequest createPaquete) {
        try {

            PaqueteResponse nuevoPaquete = paqueteService.registrarPaquete(createPaquete);

              return ResponseEntity.status(HttpStatus.CREATED)
                      .body(new ApiResponse<>(true, "Paquete registrado con éxito", nuevoPaquete));

        } catch (ResourceNotFoundException e) {
            // 3. Corregido: El error también debe devolver un objeto ApiResponse, no un String directo
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }


    @GetMapping("/paquetes")
    public ResponseEntity<ApiResponse<List<PaqueteResponse>>> listarTodosLosPaquetes() {

        List<PaqueteResponse> lista = paqueteService.listarTodosLosPaquetes();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Paquetes obtenidos con éxito", lista)
        );
    }
    @GetMapping("/paquetes/sucursal/{sucursalId}")
    public ResponseEntity<List<PaqueteResponse>> buscarPaquetes(
            @PathVariable UUID sucursalId,
            @RequestParam(required = false) String estado) {
        List<PaqueteResponse> paquetes = paqueteService.listarPorSucursalYEstado(sucursalId, estado);
        return ResponseEntity.ok(paquetes);
    }

    @DeleteMapping("/paquetes/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarPaquete(@PathVariable UUID id) {

        paqueteService.eliminarPaquete(id);

        // Retorna una respuesta exitosa con tu estructura habitual ApiResponse
        return ResponseEntity.ok(
                new ApiResponse<>(true, "El paquete ha sido eliminado correctamente", null)
        );
    }

    @PutMapping("/paquetes/{id}")
    public ResponseEntity<ApiResponse<PaqueteResponse>> actualizarPaquete(
            @PathVariable UUID id,
            @Valid @RequestBody CreatePaqueteRequest updateRequest) {

        // Llamamos al servicio para procesar la actualización
        PaqueteResponse paqueteActualizado = paqueteService.actualizarPaquete(id, updateRequest);

        return ResponseEntity.ok(
                new ApiResponse<PaqueteResponse>(true, "Paquete actualizado con éxito", paqueteActualizado)
        );
    }


}