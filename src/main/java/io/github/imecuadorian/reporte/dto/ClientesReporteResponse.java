package io.github.imecuadorian.reporte.dto;

import io.github.imecuadorian.cliente.dto.ClienteResponse;

import java.util.List;

public record ClientesReporteResponse(
        long totalClientesActivos,
        long totalClientesInactivos,
        List<ClientesPorMesResponse> clientesRegistradosPorMes,
        List<ClienteResponse> ultimosClientesRegistrados
) {
}

