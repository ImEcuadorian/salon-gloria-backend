package io.github.imecuadorian.inventario.dto;

import io.github.imecuadorian.inventario.entity.Producto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductoResponse(
        UUID id,
        String nombre,
        String descripcion,
        BigDecimal precioUnitario,
        int stockActual,
        int stockMinimo,
        String unidadMedida,
        LocalDateTime fechaActualizacion,
        boolean activo,
        boolean stockBajo,
        BigDecimal valorInventario
) {
    public static ProductoResponse from(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecioUnitario(),
                producto.getStockActual(),
                producto.getStockMinimo(),
                producto.getUnidadMedida(),
                producto.getFechaActualizacion(),
                producto.getActivo(),
                producto.verificarStockBajo(),
                producto.getPrecioUnitario()
                        .multiply(BigDecimal.valueOf(producto.getStockActual()))
        );
    }
}

