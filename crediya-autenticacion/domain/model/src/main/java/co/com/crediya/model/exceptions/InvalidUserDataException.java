package co.com.crediya.model.exceptions;

import java.util.List;

/**
 * Se lanza cuando los datos del usuario no cumplen las validaciones (campos vacíos, formato, rangos).
 */
public class InvalidUserDataException extends BusinessException {

    private final List<String> errors;

    public InvalidUserDataException(List<String> errors) {
        super("Los datos del usuario no son válidos");
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
