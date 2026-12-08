// Santiago Esquetini
// Parte 9: endpoint de ventas por empleado | Taller 24-11
package edu.comisariato.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.comisariato.api.dto.VentaEmpleadoResponse;
import edu.comisariato.api.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Empleados")
@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final VentaService servicio;

    public EmpleadoController(VentaService servicio) {
        this.servicio = servicio;
    }

    // si existe pero no vendió nada devuelve [] con 200
    @Operation(summary = "Ventas de un empleado (fn_VentasPorEmpleado)",
            description = "200 con sus ventas o [] si no vendió nada, 404 si el empleado no existe.")
    @GetMapping("/{empleadoId}/ventas")
    public List<VentaEmpleadoResponse> ventas(@PathVariable int empleadoId) {
        return servicio.ventasPorEmpleado(empleadoId);
    }
}
