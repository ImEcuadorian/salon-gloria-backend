package io.github.imecuadorian.reporte.controller;

import io.github.imecuadorian.reporte.dto.ClientesReporteResponse;
import io.github.imecuadorian.reporte.dto.InventarioReporteResponse;
import io.github.imecuadorian.reporte.dto.ProductoStockBajoResponse;
import io.github.imecuadorian.reporte.dto.ResumenReporteResponse;
import io.github.imecuadorian.reporte.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    @Operation(summary = "Consultar el resumen general")
    public ResumenReporteResponse resumen() {
        return reporteService.resumen();
    }

    @GetMapping("/clientes")
    @Operation(summary = "Generar el reporte de clientes")
    public ClientesReporteResponse clientes() {
        return reporteService.clientes();
    }

    @GetMapping("/inventario")
    @Operation(summary = "Generar el reporte de inventario")
    public InventarioReporteResponse inventario(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta
    ) {
        return reporteService.inventario(fechaDesde, fechaHasta);
    }

    @GetMapping("/productos-stock-bajo")
    @Operation(summary = "Generar el reporte de productos que requieren reposición")
    public List<ProductoStockBajoResponse> productosStockBajo() {
        return reporteService.productosStockBajo();
    }
}
