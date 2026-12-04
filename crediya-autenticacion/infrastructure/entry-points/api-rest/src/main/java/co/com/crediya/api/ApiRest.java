package co.com.crediya.api;

import co.com.crediya.api.dto.RegisterUserRequest;
import co.com.crediya.api.dto.UserResponse;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.user.UserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ENTRY POINT: recibe las peticiones HTTP del microservicio de autenticación.
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private final UserUseCase userUseCase;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> registrarUsuario(@RequestBody RegisterUserRequest request) {
        log.info("Petición recibida: POST /api/v1/usuarios");
        User saved = userUseCase.registrarUsuario(request.toDomain());
        log.info("Respuesta 201: usuario creado con id {}", saved.getIdUsuario());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.fromDomain(saved));
    }
}
