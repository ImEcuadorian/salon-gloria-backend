package io.github.imecuadorian.reporte.dto;

import io.github.imecuadorian.inventario.dto.MovimientoResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InventarioReporteResponse(
        long totalProductos,
        long productosStockBajo,
        long productosSinExistencias,
        BigDecimal valorTotalInventario,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        long totalEntradas,
        long totalSalidas,
        List<MovimientoResponse> ultimosMovimientos
) {
}

