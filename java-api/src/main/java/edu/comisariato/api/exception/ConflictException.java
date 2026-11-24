// Santiago Esquetini
// Parte 6: choque de estado, factura repetida o venta ya anulada (409) | Taller 24-11
package edu.comisariato.api.exception;

public class ConflictException extends RuntimeException {

    public ConflictException(String mensaje) {
        super(mensaje);
    }
}
