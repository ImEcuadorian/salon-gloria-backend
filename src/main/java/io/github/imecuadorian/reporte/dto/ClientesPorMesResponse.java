package io.github.imecuadorian.reporte.dto;

public record ClientesPorMesResponse(
        int anio,
        int mes,
        long total
) {
}

