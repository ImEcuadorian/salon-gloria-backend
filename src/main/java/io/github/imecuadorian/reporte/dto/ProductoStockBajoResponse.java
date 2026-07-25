package io.github.imecuadorian.reporte.dto;

import io.github.imecuadorian.inventario.entity.Producto;

import java.util.UUID;

public record ProductoStockBajoResponse(
        UUID id,
        String nombre,
        int stockActual,
        int stockMinimo,
        int faltanteParaMinimo,
        String unidadMedida
) {
    public static ProductoStockBajoResponse from(Producto producto) {
        return new ProductoStockBajoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getStockActual(),
                producto.getStockMinimo(),
                Math.max(0, producto.getStockMinimo() - producto.getStockActual()),
                producto.getUnidadMedida()
        );
    }
}

