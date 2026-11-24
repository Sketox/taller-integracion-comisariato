// Santiago Esquetini
// Parte 7: SQL de ventas, llama a los SP y a la función | Taller 24-11
package edu.comisariato.api.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.comisariato.api.dto.VentaEmpleadoResponse;
import edu.comisariato.api.dto.VentaRequest;
import edu.comisariato.api.dto.VentaResponse;

@Repository
public class VentaRepository {

    private final JdbcTemplate jdbc;

    public VentaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // devuelve el VentaID que sale por el parámetro OUTPUT del SP
    public int registrarVenta(VentaRequest v) {
        return jdbc.execute("{call dbo.usp_RegistrarVenta(?, ?, ?, ?, ?, ?, ?)}",
                (CallableStatementCallback<Integer>) cs -> {
                    cs.setString(1, v.numeroFactura());
                    cs.setInt(2, v.clienteId());
                    cs.setInt(3, v.empleadoId());
                    cs.setString(4, v.formaPago());
                    cs.setInt(5, v.productoId());
                    cs.setInt(6, v.cantidad());
                    cs.registerOutParameter(7, Types.INTEGER);
                    cs.execute();
                    return cs.getInt(7);
                });
    }

    public void anularVenta(int ventaId, int empleadoId) {
        jdbc.execute("{call dbo.usp_AnularVenta(?, ?)}",
                (CallableStatementCallback<Void>) cs -> {
                    cs.setInt(1, ventaId);
                    cs.setInt(2, empleadoId);
                    cs.execute();
                    return null;
                });
    }

    public Optional<VentaResponse> buscarVenta(int ventaId) {
        List<VentaResponse> filas = jdbc.query("""
                SELECT VentaID, NumeroFactura, ClienteID, EmpleadoID, Subtotal, IVA, Total,
                       FormaPago, Estado, FechaVenta
                FROM Ventas WHERE VentaID = ?""", this::aVenta, ventaId);
        return filas.stream().findFirst();
    }

    public boolean existeEmpleado(int empleadoId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM Empleados WHERE EmpleadoID = ?",
                Integer.class, empleadoId);
        return n != null && n > 0;
    }

    public List<VentaEmpleadoResponse> ventasPorEmpleado(int empleadoId) {
        return jdbc.query("""
                SELECT VentaID, NumeroFactura, FechaVenta, Total
                FROM dbo.fn_VentasPorEmpleado(?) ORDER BY VentaID""",
                (rs, i) -> new VentaEmpleadoResponse(
                        rs.getInt("VentaID"),
                        rs.getString("NumeroFactura"),
                        rs.getTimestamp("FechaVenta").toLocalDateTime(),
                        rs.getBigDecimal("Total")),
                empleadoId);
    }

    private VentaResponse aVenta(ResultSet rs, int i) throws SQLException {
        return new VentaResponse(
                rs.getInt("VentaID"),
                rs.getString("NumeroFactura"),
                rs.getInt("ClienteID"),
                rs.getInt("EmpleadoID"),
                rs.getBigDecimal("Subtotal"),
                rs.getBigDecimal("IVA"),
                rs.getBigDecimal("Total"),
                rs.getString("FormaPago"),
                rs.getString("Estado"),
                rs.getTimestamp("FechaVenta").toLocalDateTime());
    }
}
