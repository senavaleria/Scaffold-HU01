package co.com.crediya.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MODELO DE DOMINIO: Usuario.
 * Representa a un usuario/solicitante del sistema, sin saber nada de base de datos ni de HTTP.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class User {
    private Long idUsuario;
    private String nombre;
    private String apellido;
    private String email;
    private String documentoIdentidad;
    private String telefono;
    private LocalDate fechaNacimiento;
    private String direccion;
    private BigDecimal salarioBase;
    private Long idRol;
}
