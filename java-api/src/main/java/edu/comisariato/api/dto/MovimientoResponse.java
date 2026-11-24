// Santiago Esquetini
// Parte 5: fila de MovimientosInventario | Taller 24-11
package edu.comisariato.api.dto;

import java.time.LocalDateTime;

public record MovimientoResponse(
        int movimientoId,
        String tipoMovimiento,
        int cantidad,
        Integer stockAnterior,
        Integer stockNuevo,
        String referenciaTipo,
        Integer referenciaId,
        Integer empleadoId,
        LocalDateTime fecha) {
}
