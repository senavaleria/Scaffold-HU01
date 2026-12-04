package co.com.crediya.model.user.gateways;

import co.com.crediya.model.user.User;

/**
 * GATEWAY (puerto de salida): el "contrato" que el dominio necesita para guardar usuarios.
 * El dominio solo conoce esta interfaz; el driven adapter (JPA) es quien la implementa.
 */
public interface UserRepository {

    User save(User user);

    boolean existsByEmail(String email);
}
