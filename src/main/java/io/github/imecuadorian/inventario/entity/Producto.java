package io.github.imecuadorian.inventario.entity;

import io.github.imecuadorian.common.exception.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(name = "unidad_medida", nullable = false, length = 50)
    private String unidadMedida;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(nullable = false)
    private Boolean activo;

    protected Producto() {
    }

    private Producto(
            String nombre,
            String descripcion,
            BigDecimal precioUnitario,
            Integer stockMinimo,
            String unidadMedida
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stockActual = 0;
        this.stockMinimo = stockMinimo;
        this.unidadMedida = unidadMedida;
        this.fechaActualizacion = LocalDateTime.now();
        this.activo = true;
    }

    public static Producto registrarProducto(
            String nombre,
            String descripcion,
            BigDecimal precioUnitario,
            Integer stockMinimo,
            String unidadMedida
    ) {
        return new Producto(nombre, descripcion, precioUnitario, stockMinimo, unidadMedida);
    }

    public void actualizarStock(TipoMovimiento tipo, int cantidad) {
        switch (tipo) {
            case ENTRADA -> stockActual = Math.addExact(stockActual, cantidad);
            case SALIDA -> {
                if (cantidad > stockActual) {
                    throw new ReglaNegocioException(
                            "La cantidad solicitada supera el stock disponible");
                }
                stockActual -= cantidad;
            }
            case AJUSTE -> stockActual = cantidad;
        }
        fechaActualizacion = LocalDateTime.now();
    }

    public boolean verificarStockBajo() {
        return stockActual <= stockMinimo;
    }

    public void actualizarDatos(
            String nombre,
            String descripcion,
            BigDecimal precioUnitario,
            Integer stockMinimo,
            String unidadMedida
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stockMinimo = stockMinimo;
        this.unidadMedida = unidadMedida;
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void desactivar() {
        activo = false;
        fechaActualizacion = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public Integer getStockActual() {
        return stockActual;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public Boolean getActivo() {
        return activo;
    }
}

