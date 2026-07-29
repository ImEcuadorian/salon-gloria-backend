package io.github.imecuadorian.inventario.repository;

import io.github.imecuadorian.inventario.entity.MovimientoInventario;
import io.github.imecuadorian.inventario.entity.TipoMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MovimientoInventarioRepository
        extends JpaRepository<MovimientoInventario, UUID>,
        JpaSpecificationExecutor<MovimientoInventario> {

    @EntityGraph(attributePaths = "producto")
    List<MovimientoInventario> findTop10ByOrderByFechaMovimientoDesc();

    @EntityGraph(attributePaths = "producto")
    @Query("""
            SELECT m FROM MovimientoInventario m
            WHERE m.fechaMovimiento >= :fechaDesde
              AND m.fechaMovimiento < :fechaHasta
            ORDER BY m.fechaMovimiento DESC
            """)
    List<MovimientoInventario> buscarUltimosPorRango(
            @Param("fechaDesde") LocalDateTime fechaDesde,
            @Param("fechaHasta") LocalDateTime fechaHasta,
            Pageable pageable
    );

    @Query("""
            SELECT COALESCE(SUM(m.cantidad), 0)
            FROM MovimientoInventario m
            WHERE m.tipo = :tipo
              AND m.fechaMovimiento >= :fechaDesde
              AND m.fechaMovimiento < :fechaHasta
            """)
    long sumarCantidadPorTipo(
            @Param("tipo") TipoMovimiento tipo,
            @Param("fechaDesde") LocalDateTime fechaDesde,
            @Param("fechaHasta") LocalDateTime fechaHasta
    );
}
