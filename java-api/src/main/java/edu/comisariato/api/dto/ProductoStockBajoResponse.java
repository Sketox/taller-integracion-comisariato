// Santiago Esquetini
// Parte 5: fila de la vista vw_ProductosStockBajo | Taller 24-11
package edu.comisariato.api.dto;

public record ProductoStockBajoResponse(
        int productoId,
        String nombre,
        int stock,
        int stockMinimo,
        String categoria) {
}
