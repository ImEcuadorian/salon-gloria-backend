package io.github.imecuadorian.cliente.controller;

import io.github.imecuadorian.cliente.dto.ClienteRequest;
import io.github.imecuadorian.cliente.dto.ClienteResponse;
import io.github.imecuadorian.cliente.dto.ClienteResumenResponse;
import io.github.imecuadorian.cliente.service.ClienteService;
import io.github.imecuadorian.common.response.MensajeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @Operation(summary = "Listar y buscar clientes activos")
    public List<ClienteResponse> listar(
            @RequestParam(required = false) String search
    ) {
        return clienteService.listar(search);
    }

    @GetMapping("/resumen")
    @Operation(summary = "Consultar totales de clientes activos e inactivos")
    public ClienteResumenResponse resumen() {
        return clienteService.resumen();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un cliente")
    public ClienteResponse obtener(@PathVariable UUID id) {
        return clienteService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un cliente")
    public ResponseEntity<ClienteResponse> registrar(
            @Valid @RequestBody ClienteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clienteService.registrar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un cliente")
    public ClienteResponse actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ClienteRequest request
    ) {
        return clienteService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar un cliente")
    public MensajeResponse desactivar(@PathVariable UUID id) {
        clienteService.desactivar(id);
        return new MensajeResponse("Cliente desactivado correctamente");
    }
}
