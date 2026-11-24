// Santiago Esquetini
// Parte 5: venta que devuelve el API | Taller 24-11
package edu.comisariato.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaResponse(
        int ventaId,
        String numeroFactura,
        int clienteId,
        int empleadoId,
        BigDecimal subtotal,
        BigDecimal iva,
        BigDecimal total,
        String formaPago,
        String estado,
        LocalDateTime fechaVenta) {
}
