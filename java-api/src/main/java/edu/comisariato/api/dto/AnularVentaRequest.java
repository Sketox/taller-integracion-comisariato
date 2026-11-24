// Santiago Esquetini
// Parte 5: quién anula la venta (el SP lo pide para la bitácora) | Taller 24-11
package edu.comisariato.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AnularVentaRequest(@NotNull @Positive Integer empleadoId) {
}
