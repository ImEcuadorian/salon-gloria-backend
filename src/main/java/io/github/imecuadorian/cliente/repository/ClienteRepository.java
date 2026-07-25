package io.github.imecuadorian.cliente.repository;

import io.github.imecuadorian.cliente.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    @Query("""
            SELECT c FROM Cliente c
            WHERE c.activo = true
              AND (LOWER(c.nombre) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(c.apellido, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR c.telefono LIKE CONCAT('%', :search, '%'))
            ORDER BY c.fechaRegistro DESC
            """)
    List<Cliente> buscarActivos(@Param("search") String search);

    long countByActivoTrue();

    long countByActivoFalse();

    List<Cliente> findTop5ByOrderByFechaRegistroDesc();
}
