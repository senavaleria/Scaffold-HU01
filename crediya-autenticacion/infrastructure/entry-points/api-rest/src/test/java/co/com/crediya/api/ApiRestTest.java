package co.com.crediya.api;

import co.com.crediya.model.exceptions.EmailAlreadyRegisteredException;
import co.com.crediya.model.exceptions.InvalidUserDataException;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TestConfig.class)
class ApiRestTest {

    private static final String BODY = """
            {
              "nombre": "Ana",
              "apellido": "Pérez",
              "email": "ana@correo.com",
              "fecha_nacimiento": "1998-05-20",
              "direccion": "Calle 10 # 20-30",
              "telefono": "3001234567",
              "salario_base": 2500000
            }
            """;

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private UserUseCase userUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void debeRegistrarUsuarioYResponder201() throws Exception {
        when(userUseCase.registrarUsuario(any(User.class))).thenReturn(User.builder()
                .idUsuario(1L).nombre("Ana").apellido("Pérez").email("ana@correo.com")
                .salarioBase(new BigDecimal("2500000")).build());

        mockMvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_usuario").value(1))
                .andExpect(jsonPath("$.email").value("ana@correo.com"));
    }

    @Test
    void debeResponder400SiLosDatosSonInvalidos() throws Exception {
        when(userUseCase.registrarUsuario(any(User.class)))
                .thenThrow(new InvalidUserDataException(List.of("El campo nombre es obligatorio")));

        mockMvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("El campo nombre es obligatorio"));
    }

    @Test
    void debeResponder409SiElCorreoYaExiste() throws Exception {
        when(userUseCase.registrarUsuario(any(User.class)))
                .thenThrow(new EmailAlreadyRegisteredException("ana@correo.com"));

        mockMvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void debeResponder400SiElSalarioNoEsNumerico() throws Exception {
        String body = BODY.replace("2500000", "\"mucho\"");

        mockMvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debeResponder500ControladoAnteErrorInesperado() throws Exception {
        when(userUseCase.registrarUsuario(any(User.class))).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Ocurrió un error inesperado, intenta de nuevo más tarde"));
    }

    @Test
    void debeResponder404ParaRutaInexistente() throws Exception {
        mockMvc.perform(get("/api/v1/no-existe"))
                .andExpect(status().isNotFound());
    }
}
