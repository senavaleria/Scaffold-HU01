package co.com.crediya.usecase.user;

import co.com.crediya.model.exceptions.EmailAlreadyRegisteredException;
import co.com.crediya.model.exceptions.InvalidUserDataException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * CASO DE USO: Registrar usuarios en el sistema (HU-1).
 * Aquí viven las reglas de negocio. No depende de Spring ni de la base de datos.
 */
@RequiredArgsConstructor
public class UserUseCase {

    private static final Logger LOG = Logger.getLogger(UserUseCase.class.getName());

    private static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    private static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserRepository userRepository;

    public User registrarUsuario(User user) {
        LOG.info("Iniciando registro de usuario");

        validarDatos(user);

        String email = user.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            LOG.warning("Intento de registro con correo ya existente: " + email);
            throw new EmailAlreadyRegisteredException(email);
        }

        User userToSave = user.toBuilder()
                .idUsuario(null)
                .nombre(user.getNombre().trim())
                .apellido(user.getApellido().trim())
                .email(email)
                .build();

        User saved = userRepository.save(userToSave);
        LOG.info("Usuario registrado exitosamente con id " + saved.getIdUsuario());
        return saved;
    }

    private void validarDatos(User user) {
        List<String> errors = new ArrayList<>();

        if (user == null) {
            LOG.warning("Se recibió un usuario nulo");
            throw new InvalidUserDataException(List.of("Los datos del usuario son obligatorios"));
        }

        if (isBlank(user.getNombre())) {
            errors.add("El campo nombre es obligatorio");
        }
        if (isBlank(user.getApellido())) {
            errors.add("El campo apellido es obligatorio");
        }

        if (isBlank(user.getEmail())) {
            errors.add("El campo email es obligatorio");
        } else if (!EMAIL_PATTERN.matcher(user.getEmail().trim()).matches()) {
            errors.add("El campo email no tiene un formato válido");
        }

        BigDecimal salario = user.getSalarioBase();
        if (salario == null) {
            errors.add("El campo salario_base es obligatorio");
        } else if (salario.compareTo(SALARIO_MINIMO) < 0 || salario.compareTo(SALARIO_MAXIMO) > 0) {
            errors.add("El campo salario_base debe estar entre 0 y 15000000");
        }

        if (!errors.isEmpty()) {
            LOG.warning("Datos de usuario inválidos: " + errors);
            throw new InvalidUserDataException(errors);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
