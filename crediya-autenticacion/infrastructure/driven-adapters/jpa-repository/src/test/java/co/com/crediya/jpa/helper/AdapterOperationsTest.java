package co.com.crediya.jpa.helper;

import co.com.crediya.jpa.JPARepository;
import co.com.crediya.jpa.JPARepositoryAdapter;
import co.com.crediya.jpa.entity.UserEntity;
import co.com.crediya.model.exceptions.EmailAlreadyRegisteredException;
import co.com.crediya.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AdapterOperationsTest {

    @Mock
    private JPARepository repository;

    @Mock
    private ObjectMapper objectMapper;

    private JPARepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        adapter = new JPARepositoryAdapter(repository, objectMapper);
    }

    private User user() {
        return User.builder()
                .nombre("Ana")
                .apellido("Pérez")
                .email("ana@correo.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();
    }

    private UserEntity entity(Long id) {
        return UserEntity.builder()
                .idUsuario(id)
                .nombre("Ana")
                .apellido("Pérez")
                .email("ana@correo.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();
    }

    @Test
    void testSave() {
        when(repository.save(any(UserEntity.class))).thenReturn(entity(1L));

        User result = adapter.save(user());

        assertEquals(1L, result.getIdUsuario());
        assertEquals("ana@correo.com", result.getEmail());
    }

    @Test
    void testSaveConCorreoDuplicado() {
        when(repository.save(any(UserEntity.class)))
                .thenThrow(new DataIntegrityViolationException("unique email"));

        User user = user();
        assertThrows(EmailAlreadyRegisteredException.class, () -> adapter.save(user));
    }

    @Test
    void testExistsByEmail() {
        when(repository.existsByEmail("ana@correo.com")).thenReturn(true);

        assertTrue(adapter.existsByEmail("ana@correo.com"));
    }

    @Test
    void testFindById() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity(1L)));

        assertEquals(1L, adapter.findById(1L).getIdUsuario());
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(entity(1L), entity(2L)));

        assertEquals(2, adapter.findAll().size());
    }
}
