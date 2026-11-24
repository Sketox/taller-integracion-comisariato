// Santiago Esquetini
// Parte 7: SQL de productos, vista de stock bajo y bitácora | Taller 24-11
package edu.comisariato.api.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.comisariato.api.dto.MovimientoResponse;
import edu.comisariato.api.dto.ProductoStockBajoResponse;

@Repository
public class ProductoRepository {

    private final JdbcTemplate jdbc;

    public ProductoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<ProductoStockBajoResponse> stockBajo() {
        return jdbc.query("""
                SELECT ProductoID, Nombre, Stock, StockMinimo, Categoria
                FROM dbo.vw_ProductosStockBajo ORDER BY ProductoID""",
                (rs, i) -> new ProductoStockBajoResponse(
                        rs.getInt("ProductoID"),
                        rs.getString("Nombre"),
                        rs.getInt("Stock"),
                        rs.getInt("StockMinimo"),
                        rs.getString("Categoria")));
    }

    public boolean existeProducto(int productoId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM Productos WHERE ProductoID = ?",
                Integer.class, productoId);
        return n != null && n > 0;
    }

    public List<MovimientoResponse> movimientos(int productoId) {
        // getObject con Integer.class para no convertir los NULL en 0
        return jdbc.query("""
                SELECT MovimientoID, TipoMovimiento, Cantidad, StockAnterior, StockNuevo,
                       ReferenciaTipo, ReferenciaID, EmpleadoID, Fecha
                FROM MovimientosInventario WHERE ProductoID = ? ORDER BY MovimientoID""",
                (rs, i) -> new MovimientoResponse(
                        rs.getInt("MovimientoID"),
                        rs.getString("TipoMovimiento"),
                        rs.getInt("Cantidad"),
                        rs.getObject("StockAnterior", Integer.class),
                        rs.getObject("StockNuevo", Integer.class),
                        rs.getString("ReferenciaTipo"),
                        rs.getObject("ReferenciaID", Integer.class),
                        rs.getObject("EmpleadoID", Integer.class),
                        rs.getTimestamp("Fecha").toLocalDateTime()),
                productoId);
    }
}
