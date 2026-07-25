package io.github.imecuadorian.inventario.controller;

import io.github.imecuadorian.common.response.MensajeResponse;
import io.github.imecuadorian.inventario.dto.ProductoCreateRequest;
import io.github.imecuadorian.inventario.dto.ProductoResponse;
import io.github.imecuadorian.inventario.dto.ProductoUpdateRequest;
import io.github.imecuadorian.inventario.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos activos")
    public List<ProductoResponse> listar(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean stockBajo
    ) {
        return productoService.listar(search, stockBajo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un producto")
    public ProductoResponse obtener(@PathVariable UUID id) {
        return productoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un producto y su stock inicial")
    public ResponseEntity<ProductoResponse> registrar(
            @Valid @RequestBody ProductoCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.registrar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar los datos de un producto")
    public ProductoResponse actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ProductoUpdateRequest request
    ) {
        return productoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar un producto")
    public MensajeResponse desactivar(@PathVariable UUID id) {
        productoService.desactivar(id);
        return new MensajeResponse("Producto desactivado correctamente");
    }
}

