// Santiago Esquetini
// Parte 8: lógica de ventas, transacción y reintento por deadlock | Taller 24-11
package edu.comisariato.api.service;

import java.sql.SQLException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.retry.RetryContext;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.comisariato.api.dto.VentaEmpleadoResponse;
import edu.comisariato.api.dto.VentaRequest;
import edu.comisariato.api.dto.VentaResponse;
import edu.comisariato.api.exception.BusinessException;
import edu.comisariato.api.exception.ConflictException;
import edu.comisariato.api.exception.NotFoundException;
import edu.comisariato.api.repository.VentaRepository;

@Service
public class VentaService {

    private static final Logger log = LoggerFactory.getLogger(VentaService.class);

    private final VentaRepository repo;

    public VentaService(VentaRepository repo) {
        this.repo = repo;
    }

    // 2 intentos en total: el normal y uno más después de 1 segundo si hubo deadlock (1205)
    @Retryable(retryFor = PessimisticLockingFailureException.class, maxAttempts = 2,
            backoff = @Backoff(delay = 1000))
    @Transactional
    public VentaResponse registrar(VentaRequest req) {
        try {
            int ventaId = repo.registrarVenta(req);
            VentaResponse venta = repo.buscarVenta(ventaId).orElseThrow();
            log.info("Venta registrada: id={} factura={} total={}", ventaId, venta.numeroFactura(), venta.total());
            return venta;
        } catch (PessimisticLockingFailureException e) {
            avisarDeadlock("registrar factura " + req.numeroFactura());
            throw e;
        } catch (DataAccessException e) {
            throw traducir(e);
        }
    }

    @Retryable(retryFor = PessimisticLockingFailureException.class, maxAttempts = 2,
            backoff = @Backoff(delay = 1000))
    @Transactional
    public VentaResponse anular(int ventaId, int empleadoId) {
        try {
            repo.anularVenta(ventaId, empleadoId);
            VentaResponse venta = repo.buscarVenta(ventaId).orElseThrow();
            log.info("Venta anulada: id={} por empleado={}", ventaId, empleadoId);
            return venta;
        } catch (PessimisticLockingFailureException e) {
            avisarDeadlock("anular venta " + ventaId);
            throw e;
        } catch (DataAccessException e) {
            throw traducir(e);
        }
    }

    public List<VentaEmpleadoResponse> ventasPorEmpleado(int empleadoId) {
        if (!repo.existeEmpleado(empleadoId)) {
            throw new NotFoundException("El empleado " + empleadoId + " no existe");
        }
        List<VentaEmpleadoResponse> ventas = repo.ventasPorEmpleado(empleadoId);
        log.info("Ventas del empleado {}: {}", empleadoId, ventas.size());
        return ventas;
    }

    private void avisarDeadlock(String operacion) {
        RetryContext ctx = RetrySynchronizationManager.getContext();
        int intento = ctx == null ? 1 : ctx.getRetryCount() + 1;
        log.warn("Deadlock (1205) al {} en el intento {}. Se hace rollback y se reintenta 1 vez", operacion, intento);
    }

    // cada código que lanza SQL Server o los SP se pasa a su excepción
    private RuntimeException traducir(DataAccessException e) {
        SQLException sql = buscarSqlException(e);
        int codigo = sql == null ? 0 : sql.getErrorCode();
        String mensaje = sql == null ? "" : sql.getMessage();
        return switch (codigo) {
            case 2627, 2601 -> new ConflictException("El NumeroFactura ya existe");
            case 50001 -> new NotFoundException("Producto inexistente o inactivo");
            case 50002 -> new BusinessException("Stock insuficiente para la venta");
            case 50003 -> new NotFoundException("La venta no existe");
            case 50004 -> new ConflictException("La venta ya está anulada");
            // 547 es la FK: el cliente o el empleado no existen
            case 547 -> new NotFoundException(mensaje.contains("Clientes")
                    ? "El cliente no existe" : "El empleado no existe");
            default -> e;
        };
    }

    private SQLException buscarSqlException(Throwable t) {
        while (t != null) {
            if (t instanceof SQLException s) {
                return s;
            }
            t = t.getCause();
        }
        return null;
    }
}
