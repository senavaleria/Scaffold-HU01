package co.com.crediya.model.rol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODELO DE DOMINIO: Rol (según el modelo de datos: un rol tiene muchos usuarios).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Rol {
    private Long idRol;
    private String nombre;
    private String descripcion;
}
