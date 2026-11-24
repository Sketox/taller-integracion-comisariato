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

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final VentaService servicio;

    public EmpleadoController(VentaService servicio) {
        this.servicio = servicio;
    }

    // si existe pero no vendió nada devuelve [] con 200
    @GetMapping("/{empleadoId}/ventas")
    public List<VentaEmpleadoResponse> ventas(@PathVariable int empleadoId) {
        return servicio.ventasPorEmpleado(empleadoId);
    }
}
