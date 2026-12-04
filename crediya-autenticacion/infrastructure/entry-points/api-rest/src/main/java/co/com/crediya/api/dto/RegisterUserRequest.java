package co.com.crediya.api.dto;

import co.com.crediya.model.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada: el JSON que llega en el POST /api/v1/usuarios.
 */
public record RegisterUserRequest(
        @JsonProperty("nombre") String nombre,
        @JsonProperty("apellido") String apellido,
        @JsonProperty("email") String email,
        @JsonProperty("documento_identidad") String documentoIdentidad,
        @JsonProperty("telefono") String telefono,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        @JsonProperty("direccion") String direccion,
        @JsonProperty("salario_base") BigDecimal salarioBase,
        @JsonProperty("id_rol") Long idRol
) {
    public User toDomain() {
        return User.builder()
                .nombre(nombre)
                .apellido(apellido)
                .email(email)
                .documentoIdentidad(documentoIdentidad)
                .telefono(telefono)
                .fechaNacimiento(fechaNacimiento)
                .direccion(direccion)
                .salarioBase(salarioBase)
                .idRol(idRol)
                .build();
    }
}
