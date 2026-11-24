// Santiago Esquetini
// Parte 6: regla de negocio rota, por ejemplo stock insuficiente (422) | Taller 24-11
package edu.comisariato.api.exception;

public class BusinessException extends RuntimeException {

    public BusinessException(String mensaje) {
        super(mensaje);
    }
}
