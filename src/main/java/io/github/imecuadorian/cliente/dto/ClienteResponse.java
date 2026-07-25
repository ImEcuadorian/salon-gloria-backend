package io.github.imecuadorian.cliente.dto;

import io.github.imecuadorian.cliente.entity.Cliente;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String nombre,
        String apellido,
        String telefono,
        String correo,
        String direccion,
        LocalDateTime fechaRegistro,
        boolean activo
) {
    public static ClienteResponse from(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getTelefono(),
                cliente.getCorreo(),
                cliente.getDireccion(),
                cliente.getFechaRegistro(),
                cliente.getActivo()
        );
    }
}

