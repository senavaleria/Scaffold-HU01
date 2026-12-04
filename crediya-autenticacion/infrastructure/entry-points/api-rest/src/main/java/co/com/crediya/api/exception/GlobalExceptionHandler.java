package co.com.crediya.api.exception;

import co.com.crediya.api.dto.ApiErrorResponse;
import co.com.crediya.model.exceptions.EmailAlreadyRegisteredException;
import co.com.crediya.model.exceptions.InvalidUserDataException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Atrapa TODAS las excepciones y las convierte en una respuesta JSON clara y controlada.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidUserDataException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidData(InvalidUserDataException ex) {
        log.warn("Validación fallida: {}", ex.getErrors());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), ex.getErrors());
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailDuplicated(EmailAlreadyRegisteredException ex) {
        log.warn("Conflicto: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), List.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        log.warn("Cuerpo de la petición inválido: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es válido",
                List.of("Revisa que el JSON esté bien escrito, que salario_base sea numérico "
                        + "y que fecha_nacimiento tenga el formato yyyy-MM-dd"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex) {
        // Errores propios de Spring MVC (404, 405, 415...) conservan su código HTTP
        if (ex instanceof ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            log.warn("Error de la petición ({}): {}", status.value(), ex.getMessage());
            HttpStatus httpStatus = HttpStatus.resolve(status.value());
            String reason = httpStatus != null ? httpStatus.getReasonPhrase() : "Error";
            return ResponseEntity.status(status)
                    .body(ApiErrorResponse.of(status.value(), reason, "La petición no se pudo procesar", List.of()));
        }
        log.error("Error inesperado procesando la petición", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado, intenta de nuevo más tarde", List.of());
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String message, List<String> details) {
        return ResponseEntity.status(status)
                .body(ApiErrorResponse.of(status.value(), status.getReasonPhrase(), message, details));
    }
}
