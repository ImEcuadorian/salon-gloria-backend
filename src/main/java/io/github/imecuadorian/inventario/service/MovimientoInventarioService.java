package io.github.imecuadorian.inventario.service;

import io.github.imecuadorian.common.exception.RecursoNoEncontradoException;
import io.github.imecuadorian.inventario.dto.MovimientoRequest;
import io.github.imecuadorian.inventario.dto.MovimientoResponse;
import io.github.imecuadorian.inventario.entity.MovimientoInventario;
import io.github.imecuadorian.inventario.entity.Producto;
import io.github.imecuadorian.inventario.entity.TipoMovimiento;
import io.github.imecuadorian.inventario.repository.MovimientoInventarioRepository;
import io.github.imecuadorian.inventario.repository.ProductoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MovimientoInventarioService {

    private static final LocalDateTime FECHA_MINIMA =
            LocalDateTime.of(1900, 1, 1, 0, 0);
    private static final LocalDateTime FECHA_MAXIMA =
            LocalDateTime.of(3000, 1, 1, 0, 0);

    private final ProductoRepository productoRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    public MovimientoInventarioService(
            ProductoRepository productoRepository,
            MovimientoInventarioRepository movimientoRepository
    ) {
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional
    public MovimientoResponse registrar(MovimientoRequest request) {
        return registrar(
                request.productoId(),
                request.tipo(),
                request.cantidad(),
                request.motivo(),
                usuarioActual()
        );
    }

    @Transactional
    public MovimientoResponse registrar(
            UUID productoId,
            TipoMovimiento tipo,
            int cantidad,
            String motivo,
            String usuarioResponsable
    ) {
        Producto producto = productoRepository.buscarPorIdConBloqueo(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con identificador " + productoId));
        if (!producto.getActivo()) {
            throw new RecursoNoEncontradoException("El producto se encuentra inactivo");
        }

        producto.actualizarStock(tipo, cantidad);
        MovimientoInventario movimiento = new MovimientoInventario(
                producto,
                tipo,
                cantidad,
                motivo.trim(),
                usuarioResponsable
        );
        return MovimientoResponse.from(movimientoRepository.save(movimiento));
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(
            UUID productoId,
            TipoMovimiento tipo,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) {
        LocalDateTime desde =
                fechaDesde == null ? FECHA_MINIMA : fechaDesde.atStartOfDay();
        LocalDateTime hastaExclusiva =
                fechaHasta == null
                        ? FECHA_MAXIMA
                        : fechaHasta.plusDays(1).atStartOfDay();

        Specification<MovimientoInventario> filtros = (root, query, builder) -> {
            var condiciones = new ArrayList<jakarta.persistence.criteria.Predicate>();
            condiciones.add(builder.greaterThanOrEqualTo(
                    root.<LocalDateTime>get("fechaMovimiento"), desde));
            condiciones.add(builder.lessThan(
                    root.<LocalDateTime>get("fechaMovimiento"), hastaExclusiva));
            if (productoId != null) {
                condiciones.add(builder.equal(
                        root.get("producto").get("id"), productoId));
            }
            if (tipo != null) {
                condiciones.add(builder.equal(root.get("tipo"), tipo));
            }
            return builder.and(condiciones.toArray(
                    jakarta.persistence.criteria.Predicate[]::new));
        };

        return movimientoRepository.findAll(
                        filtros, Sort.by(Sort.Direction.DESC, "fechaMovimiento"))
                .stream()
                .map(MovimientoResponse::from)
                .toList();
    }

    private String usuarioActual() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "sistema";
        }
        return authentication.getName();
    }
}
