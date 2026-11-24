// Santiago Esquetini
// Parte 9: endpoints de productos | Taller 24-11
package edu.comisariato.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.comisariato.api.dto.MovimientoResponse;
import edu.comisariato.api.dto.ProductoStockBajoResponse;
import edu.comisariato.api.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/stock-bajo")
    public List<ProductoStockBajoResponse> stockBajo() {
        return servicio.stockBajo();
    }

    @GetMapping("/{productoId}/movimientos")
    public List<MovimientoResponse> movimientos(@PathVariable int productoId) {
        return servicio.movimientos(productoId);
    }
}
