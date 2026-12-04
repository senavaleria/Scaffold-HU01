package co.com.crediya.api.dto;

import co.com.crediya.model.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida: el JSON que se devuelve cuando el usuario se registra.
 */
public record UserResponse(
        @JsonProperty("id_usuario") Long idUsuario,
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
    public static UserResponse fromDomain(User user) {
        return new UserResponse(
                user.getIdUsuario(),
                user.getNombre(),
                user.getApellido(),
                user.getEmail(),
                user.getDocumentoIdentidad(),
                user.getTelefono(),
                user.getFechaNacimiento(),
                user.getDireccion(),
                user.getSalarioBase(),
                user.getIdRol()
        );
    }
}
