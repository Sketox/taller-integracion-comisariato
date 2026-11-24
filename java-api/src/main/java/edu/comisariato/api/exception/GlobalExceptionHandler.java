// Santiago Esquetini
// Parte 6: convierte cada error en su código HTTP y lo deja en el log | Taller 24-11
package edu.comisariato.api.exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String campos = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return responder(HttpStatus.BAD_REQUEST, "Datos inválidos -> " + campos, req, null);
    }

    // JSON mal armado o un id que no es número
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail malFormado(Exception ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "La petición está mal formada", req, null);
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail noEncontrado(NotFoundException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), req, ex);
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail conflicto(ConflictException ex, HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), req, ex);
    }

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail negocio(BusinessException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), req, ex);
    }

    // llega aquí solo si el deadlock se repitió después del reintento
    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ProblemDetail deadlock(PessimisticLockingFailureException ex, HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, "Deadlock repetido, intente de nuevo", req, ex);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail inesperado(Exception ex, HttpServletRequest req) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error inesperado en el servidor", req, ex);
    }

    private ProblemDetail responder(HttpStatus estado, String mensaje, HttpServletRequest req, Exception ex) {
        String contexto = req.getMethod() + " " + req.getRequestURI();
        if (ex != null) {
            log.error("{} -> {} {}", contexto, estado.value(), mensaje, ex);
        } else {
            log.error("{} -> {} {}", contexto, estado.value(), mensaje);
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, mensaje);
        problema.setProperty("ruta", contexto);
        return problema;
    }
}
