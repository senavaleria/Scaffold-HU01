package co.com.crediya.model.exceptions;

/**
 * Se lanza cuando el correo electrónico ya pertenece a otro usuario.
 */
public class EmailAlreadyRegisteredException extends BusinessException {

    public EmailAlreadyRegisteredException(String email) {
        super("El correo electrónico " + email + " ya está registrado");
    }
}
