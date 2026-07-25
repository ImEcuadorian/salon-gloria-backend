package io.github.imecuadorian.inventario.dto;

import io.github.imecuadorian.inventario.entity.MovimientoInventario;
import io.github.imecuadorian.inventario.entity.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.UUID;

public record MovimientoResponse(
        UUID id,
        UUID productoId,
        String productoNombre,
        TipoMovimiento tipo,
        int cantidad,
        String motivo,
        LocalDateTime fechaMovimiento,
        String usuarioResponsable
) {
    public static MovimientoResponse from(MovimientoInventario movimiento) {
        return new MovimientoResponse(
                movimiento.getId(),
                movimiento.getProducto().getId(),
                movimiento.getProducto().getNombre(),
                movimiento.getTipo(),
                movimiento.getCantidad(),
                movimiento.getMotivo(),
                movimiento.getFechaMovimiento(),
                movimiento.getUsuarioResponsable()
        );
    }
}

