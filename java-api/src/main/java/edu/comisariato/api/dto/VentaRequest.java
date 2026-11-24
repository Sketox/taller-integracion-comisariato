// Santiago Esquetini
// Parte 5: datos que llegan para registrar una venta | Taller 24-11
package edu.comisariato.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// no hay campo Total: lo calcula el SP
public record VentaRequest(
        @NotBlank @Size(max = 20) String numeroFactura,
        @NotNull @Positive Integer clienteId,
        @NotNull @Positive Integer empleadoId,
        @NotBlank @Size(max = 30) String formaPago,
        @NotNull @Positive Integer productoId,
        @NotNull @Positive Integer cantidad) {
}
