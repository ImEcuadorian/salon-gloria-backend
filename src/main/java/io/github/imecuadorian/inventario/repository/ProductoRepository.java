package io.github.imecuadorian.inventario.repository;

import io.github.imecuadorian.inventario.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoRepository extends JpaRepository<Producto, UUID> {

    @Query("""
            SELECT p FROM Producto p
            WHERE p.activo = true
              AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :search, '%'))
              AND (:stockBajo = false
                   OR p.stockActual <= p.stockMinimo)
            ORDER BY p.nombre
            """)
    List<Producto> buscarActivos(
            @Param("search") String search,
            @Param("stockBajo") boolean stockBajo
    );

    @Query("""
            SELECT p FROM Producto p
            WHERE p.activo = true AND p.stockActual <= p.stockMinimo
            ORDER BY p.stockActual, p.nombre
            """)
    List<Producto> buscarStockBajo();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, UUID id);

    long countByActivoTrue();

    @Query("""
            SELECT COUNT(p) FROM Producto p
            WHERE p.activo = true AND p.stockActual <= p.stockMinimo
            """)
    long contarStockBajo();

    @Query("""
            SELECT COUNT(p) FROM Producto p
            WHERE p.activo = true AND p.stockActual = 0
            """)
    long contarSinExistencias();

    @Query("""
            SELECT COALESCE(SUM(p.precioUnitario * p.stockActual), 0)
            FROM Producto p WHERE p.activo = true
            """)
    BigDecimal calcularValorInventario();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> buscarPorIdConBloqueo(@Param("id") UUID id);
}
