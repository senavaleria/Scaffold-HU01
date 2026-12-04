package co.com.crediya.model.exceptions;

/**
 * Excepción base del dominio: errores de reglas de negocio (no son fallas técnicas).
 */
public abstract class BusinessException extends RuntimeException {

    protected BusinessException(String message) {
        super(message);
    }
}
