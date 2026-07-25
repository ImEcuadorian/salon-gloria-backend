package io.github.imecuadorian.reporte.dto;

import java.math.BigDecimal;

public record ResumenReporteResponse(
        long totalClientesActivos,
        long totalProductosActivos,
        long productosStockBajo,
        BigDecimal valorTotalInventario,
        long totalEntradas,
        long totalSalidas
) {
}

