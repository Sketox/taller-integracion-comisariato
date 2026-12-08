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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Productos")
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Productos con stock bajo (vw_ProductosStockBajo)",
            description = "200 con la lista, puede venir vacía.")
    @GetMapping("/stock-bajo")
    public List<ProductoStockBajoResponse> stockBajo() {
        return servicio.stockBajo();
    }

    @Operation(summary = "Movimientos de inventario de un producto",
            description = "200 con la lista, 404 si el producto no existe.")
    @GetMapping("/{productoId}/movimientos")
    public List<MovimientoResponse> movimientos(@PathVariable int productoId) {
        return servicio.movimientos(productoId);
    }
}
