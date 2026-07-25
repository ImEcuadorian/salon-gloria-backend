package io.github.imecuadorian.inventario.controller;

import io.github.imecuadorian.inventario.dto.MovimientoRequest;
import io.github.imecuadorian.inventario.dto.MovimientoResponse;
import io.github.imecuadorian.inventario.dto.ProductoResponse;
import io.github.imecuadorian.inventario.entity.TipoMovimiento;
import io.github.imecuadorian.inventario.service.MovimientoInventarioService;
import io.github.imecuadorian.inventario.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario")
public class InventarioController {

    private final MovimientoInventarioService movimientoService;
    private final ProductoService productoService;

    public InventarioController(
            MovimientoInventarioService movimientoService,
            ProductoService productoService
    ) {
        this.movimientoService = movimientoService;
        this.productoService = productoService;
    }

    @PostMapping("/movimientos")
    @Operation(summary = "Registrar una entrada, salida o ajuste")
    public ResponseEntity<MovimientoResponse> registrarMovimiento(
            @Valid @RequestBody MovimientoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.registrar(request));
    }

    @GetMapping("/movimientos")
    @Operation(summary = "Listar y filtrar movimientos de inventario")
    public List<MovimientoResponse> listarMovimientos(
            @RequestParam(required = false) UUID productoId,
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta
    ) {
        return movimientoService.listar(productoId, tipo, fechaDesde, fechaHasta);
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Listar productos con stock bajo")
    public List<ProductoResponse> stockBajo() {
        return productoService.stockBajo();
    }
}
