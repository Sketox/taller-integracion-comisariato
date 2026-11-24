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
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService servicio;

    public VentaController(VentaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaResponse registrar(@Valid @RequestBody VentaRequest req) {
        return servicio.registrar(req);
    }

    @PostMapping("/{ventaId}/anular")
    public VentaResponse anular(@PathVariable int ventaId, @Valid @RequestBody AnularVentaRequest req) {
        return servicio.anular(ventaId, req.empleadoId());
    }
}
