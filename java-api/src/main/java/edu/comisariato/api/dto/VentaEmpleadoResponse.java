// Santiago Esquetini
// Parte 5: fila de la función fn_VentasPorEmpleado | Taller 24-11
package edu.comisariato.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaEmpleadoResponse(
        int ventaId,
        String numeroFactura,
        LocalDateTime fechaVenta,
        BigDecimal total) {
}
