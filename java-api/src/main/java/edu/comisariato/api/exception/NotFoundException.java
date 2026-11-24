// Santiago Esquetini
// Parte 6: no existe lo que se busca (404) | Taller 24-11
package edu.comisariato.api.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String mensaje) {
        super(mensaje);
    }
}
