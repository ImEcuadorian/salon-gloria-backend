package io.github.imecuadorian.inventario.service;

import io.github.imecuadorian.common.exception.RecursoDuplicadoException;
import io.github.imecuadorian.common.exception.RecursoNoEncontradoException;
import io.github.imecuadorian.inventario.dto.ProductoCreateRequest;
import io.github.imecuadorian.inventario.dto.ProductoResponse;
import io.github.imecuadorian.inventario.dto.ProductoUpdateRequest;
import io.github.imecuadorian.inventario.entity.Producto;
import io.github.imecuadorian.inventario.entity.TipoMovimiento;
import io.github.imecuadorian.inventario.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final MovimientoInventarioService movimientoService;

    public ProductoService(
            ProductoRepository productoRepository,
            MovimientoInventarioService movimientoService
    ) {
        this.productoRepository = productoRepository;
        this.movimientoService = movimientoService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String search, Boolean stockBajo) {
        String filtro = search == null ? "" : search.trim();
        return productoRepository.buscarActivos(
                        filtro, Boolean.TRUE.equals(stockBajo))
                .stream()
                .map(ProductoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(UUID id) {
        return ProductoResponse.from(buscarPorId(id));
    }

    @Transactional
    public ProductoResponse registrar(ProductoCreateRequest request) {
        String nombre = request.nombre().trim();
        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new RecursoDuplicadoException(
                    "Ya existe un producto con el nombre indicado");
        }

        Producto producto = Producto.registrarProducto(
                nombre,
                normalizarOpcional(request.descripcion()),
                request.precioUnitario(),
                request.stockMinimo(),
                request.unidadMedida().trim()
        );
        productoRepository.saveAndFlush(producto);

        if (request.stockInicial() > 0) {
            movimientoService.registrar(
                    producto.getId(),
                    TipoMovimiento.ENTRADA,
                    request.stockInicial(),
                    "Stock inicial del producto",
                    "sistema"
            );
        }
        return ProductoResponse.from(producto);
    }

    @Transactional
    public ProductoResponse actualizar(UUID id, ProductoUpdateRequest request) {
        Producto producto = buscarPorId(id);
        String nombre = request.nombre().trim();
        if (productoRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new RecursoDuplicadoException(
                    "Ya existe un producto con el nombre indicado");
        }

        producto.actualizarDatos(
                nombre,
                normalizarOpcional(request.descripcion()),
                request.precioUnitario(),
                request.stockMinimo(),
                request.unidadMedida().trim()
        );
        return ProductoResponse.from(producto);
    }

    @Transactional
    public void desactivar(UUID id) {
        buscarPorId(id).desactivar();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> stockBajo() {
        return productoRepository.buscarStockBajo().stream()
                .map(ProductoResponse::from)
                .toList();
    }

    private Producto buscarPorId(UUID id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con identificador " + id));
    }

    private String normalizarOpcional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
