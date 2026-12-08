// Santiago Esquetini
// Parte 9: endpoints de ventas | Taller 24-11
package edu.comisariato.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import edu.comisariato.api.dto.AnularVentaRequest;
import edu.comisariato.api.dto.VentaRequest;
import edu.comisariato.api.dto.VentaResponse;
import edu.comisariato.api.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Ventas")
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService servicio;

    public VentaController(VentaService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Registrar una venta (usp_RegistrarVenta)",
            description = "201 creada, 400 falta un dato, 404 cliente/empleado/producto no existe, "
                    + "409 factura repetida, 422 stock insuficiente. El total lo calcula el SP.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaResponse registrar(@Valid @RequestBody VentaRequest req) {
        return servicio.registrar(req);
    }

    @Operation(summary = "Anular una venta (usp_AnularVenta)",
            description = "200 anulada, 404 la venta no existe, 409 ya estaba anulada.")
    @PostMapping("/{ventaId}/anular")
    public VentaResponse anular(@PathVariable int ventaId, @Valid @RequestBody AnularVentaRequest req) {
        return servicio.anular(ventaId, req.empleadoId());
    }
}
