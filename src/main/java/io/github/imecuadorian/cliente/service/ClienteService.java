package io.github.imecuadorian.cliente.service;

import io.github.imecuadorian.cliente.dto.ClienteRequest;
import io.github.imecuadorian.cliente.dto.ClienteResponse;
import io.github.imecuadorian.cliente.dto.ClienteResumenResponse;
import io.github.imecuadorian.cliente.entity.Cliente;
import io.github.imecuadorian.cliente.repository.ClienteRepository;
import io.github.imecuadorian.common.exception.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String search) {
        String filtro = search == null ? "" : search.trim();
        return clienteRepository.buscarActivos(filtro).stream()
                .map(ClienteResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(UUID id) {
        return ClienteResponse.from(buscarPorId(id));
    }

    @Transactional
    public ClienteResponse registrar(ClienteRequest request) {
        Cliente cliente = Cliente.registrarCliente(
                request.nombre().trim(),
                normalizarOpcional(request.apellido()),
                request.telefono().trim(),
                normalizarOpcional(request.correo()),
                normalizarOpcional(request.direccion())
        );
        return ClienteResponse.from(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(UUID id, ClienteRequest request) {
        Cliente cliente = buscarPorId(id);
        cliente.actualizarDatos(
                request.nombre().trim(),
                normalizarOpcional(request.apellido()),
                request.telefono().trim(),
                normalizarOpcional(request.correo()),
                normalizarOpcional(request.direccion())
        );
        return ClienteResponse.from(cliente);
    }

    @Transactional
    public void desactivar(UUID id) {
        Cliente cliente = buscarPorId(id);
        cliente.desactivarCliente();
    }

    @Transactional(readOnly = true)
    public ClienteResumenResponse resumen() {
        return new ClienteResumenResponse(
                clienteRepository.countByActivoTrue(),
                clienteRepository.countByActivoFalse()
        );
    }

    private Cliente buscarPorId(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el cliente con identificador " + id));
    }

    private String normalizarOpcional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
