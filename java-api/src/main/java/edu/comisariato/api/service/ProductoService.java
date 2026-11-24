// Santiago Esquetini
// Parte 8: lógica de productos | Taller 24-11
package edu.comisariato.api.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import edu.comisariato.api.dto.MovimientoResponse;
import edu.comisariato.api.dto.ProductoStockBajoResponse;
import edu.comisariato.api.exception.NotFoundException;
import edu.comisariato.api.repository.ProductoRepository;

@Service
public class ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);

    private final ProductoRepository repo;

    public ProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    public List<ProductoStockBajoResponse> stockBajo() {
        List<ProductoStockBajoResponse> lista = repo.stockBajo();
        log.info("Productos con stock bajo: {}", lista.size());
        return lista;
    }

    public List<MovimientoResponse> movimientos(int productoId) {
        if (!repo.existeProducto(productoId)) {
            throw new NotFoundException("El producto " + productoId + " no existe");
        }
        List<MovimientoResponse> lista = repo.movimientos(productoId);
        log.info("Movimientos del producto {}: {}", productoId, lista.size());
        return lista;
    }
}
