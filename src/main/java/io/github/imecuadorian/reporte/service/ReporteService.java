package io.github.imecuadorian.reporte.service;

import io.github.imecuadorian.cliente.dto.ClienteResponse;
import io.github.imecuadorian.cliente.entity.Cliente;
import io.github.imecuadorian.cliente.repository.ClienteRepository;
import io.github.imecuadorian.common.exception.ReglaNegocioException;
import io.github.imecuadorian.inventario.dto.MovimientoResponse;
import io.github.imecuadorian.inventario.entity.TipoMovimiento;
import io.github.imecuadorian.inventario.repository.MovimientoInventarioRepository;
import io.github.imecuadorian.inventario.repository.ProductoRepository;
import io.github.imecuadorian.reporte.dto.ClientesPorMesResponse;
import io.github.imecuadorian.reporte.dto.ClientesReporteResponse;
import io.github.imecuadorian.reporte.dto.InventarioReporteResponse;
import io.github.imecuadorian.reporte.dto.ProductoStockBajoResponse;
import io.github.imecuadorian.reporte.dto.ResumenReporteResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private static final LocalDateTime FECHA_MINIMA =
            LocalDateTime.of(1900, 1, 1, 0, 0);
    private static final LocalDateTime FECHA_MAXIMA =
            LocalDateTime.of(3000, 1, 1, 0, 0);

    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    public ReporteService(
            ClienteRepository clienteRepository,
            ProductoRepository productoRepository,
            MovimientoInventarioRepository movimientoRepository
    ) {
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public ResumenReporteResponse resumen() {
        return new ResumenReporteResponse(
                clienteRepository.countByActivoTrue(),
                productoRepository.countByActivoTrue(),
                productoRepository.contarStockBajo(),
                productoRepository.calcularValorInventario(),
                movimientoRepository.sumarCantidadPorTipo(
                        TipoMovimiento.ENTRADA, FECHA_MINIMA, FECHA_MAXIMA),
                movimientoRepository.sumarCantidadPorTipo(
                        TipoMovimiento.SALIDA, FECHA_MINIMA, FECHA_MAXIMA)
        );
    }

    @Transactional(readOnly = true)
    public ClientesReporteResponse clientes() {
        Map<YearMonth, Long> porMes = new LinkedHashMap<>();
        clienteRepository.findAll().stream()
                .sorted(Comparator.comparing(Cliente::getFechaRegistro))
                .forEach(cliente -> porMes.merge(
                        YearMonth.from(cliente.getFechaRegistro()), 1L, Long::sum));

        List<ClientesPorMesResponse> meses = porMes.entrySet().stream()
                .map(entry -> new ClientesPorMesResponse(
                        entry.getKey().getYear(),
                        entry.getKey().getMonthValue(),
                        entry.getValue()))
                .toList();

        List<ClienteResponse> ultimos = clienteRepository
                .findTop5ByOrderByFechaRegistroDesc()
                .stream()
                .map(ClienteResponse::from)
                .toList();

        return new ClientesReporteResponse(
                clienteRepository.countByActivoTrue(),
                clienteRepository.countByActivoFalse(),
                meses,
                ultimos
        );
    }

    @Transactional(readOnly = true)
    public InventarioReporteResponse inventario(
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) {
        validarRango(fechaDesde, fechaHasta);
        LocalDateTime desde =
                fechaDesde == null ? FECHA_MINIMA : fechaDesde.atStartOfDay();
        LocalDateTime hastaExclusiva =
                fechaHasta == null
                        ? FECHA_MAXIMA
                        : fechaHasta.plusDays(1).atStartOfDay();

        List<MovimientoResponse> ultimos = movimientoRepository
                .buscarUltimosPorRango(
                        desde,
                        hastaExclusiva,
                        PageRequest.of(0, 10)
                )
                .stream()
                .map(MovimientoResponse::from)
                .toList();

        return new InventarioReporteResponse(
                productoRepository.countByActivoTrue(),
                productoRepository.contarStockBajo(),
                productoRepository.contarSinExistencias(),
                productoRepository.calcularValorInventario(),
                fechaDesde,
                fechaHasta,
                movimientoRepository.sumarCantidadPorTipo(
                        TipoMovimiento.ENTRADA, desde, hastaExclusiva),
                movimientoRepository.sumarCantidadPorTipo(
                        TipoMovimiento.SALIDA, desde, hastaExclusiva),
                ultimos
        );
    }

    @Transactional(readOnly = true)
    public List<ProductoStockBajoResponse> productosStockBajo() {
        return productoRepository.buscarStockBajo().stream()
                .map(ProductoStockBajoResponse::from)
                .toList();
    }

    private void validarRango(LocalDate fechaDesde, LocalDate fechaHasta) {
        if (fechaDesde != null && fechaHasta != null
                && fechaDesde.isAfter(fechaHasta)) {
            throw new ReglaNegocioException(
                    "La fecha desde no puede ser posterior a la fecha hasta");
        }
    }
}
