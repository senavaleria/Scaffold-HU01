package co.com.crediya.usecase.user;

import co.com.crediya.model.exceptions.EmailAlreadyRegisteredException;
import co.com.crediya.model.exceptions.InvalidUserDataException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserUseCaseTest {

    private UserRepository userRepository;
    private UserUseCase userUseCase;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userUseCase = new UserUseCase(userRepository);
    }

    private User usuarioValido() {
        return User.builder()
                .nombre("Ana")
                .apellido("Pérez")
                .email("Ana@Correo.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();
    }

    @Test
    void debeRegistrarUsuarioValido() {
        when(userRepository.existsByEmail("ana@correo.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> ((User) inv.getArgument(0)).toBuilder().idUsuario(1L).build());

        User result = userUseCase.registrarUsuario(usuarioValido());

        assertEquals(1L, result.getIdUsuario());
        assertEquals("ana@correo.com", result.getEmail());
    }

    @Test
    void debeFallarSiElCorreoYaExiste() {
        when(userRepository.existsByEmail("ana@correo.com")).thenReturn(true);

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> userUseCase.registrarUsuario(usuarioValido()));
        verify(userRepository, never()).save(any());
    }

    @Test
    void debeFallarSiFaltanCamposObligatorios() {
        User user = User.builder().nombre(" ").build();

        InvalidUserDataException ex = assertThrows(InvalidUserDataException.class,
                () -> userUseCase.registrarUsuario(user));

        assertEquals(4, ex.getErrors().size());
        verify(userRepository, never()).save(any());
    }

    @Test
    void debeFallarSiElEmailNoTieneFormatoValido() {
        User user = usuarioValido().toBuilder().email("correo-sin-arroba").build();

        InvalidUserDataException ex = assertThrows(InvalidUserDataException.class,
                () -> userUseCase.registrarUsuario(user));

        assertTrue(ex.getErrors().get(0).contains("email"));
    }

    @Test
    void debeFallarSiElSalarioEstaFueraDeRango() {
        User user = usuarioValido().toBuilder().salarioBase(new BigDecimal("15000001")).build();

        assertThrows(InvalidUserDataException.class, () -> userUseCase.registrarUsuario(user));

        User negativo = usuarioValido().toBuilder().salarioBase(new BigDecimal("-1")).build();

        assertThrows(InvalidUserDataException.class, () -> userUseCase.registrarUsuario(negativo));
    }
}
