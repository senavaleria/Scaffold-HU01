package co.com.crediya.jpa;

import co.com.crediya.jpa.entity.UserEntity;
import co.com.crediya.jpa.helper.AdapterOperations;
import co.com.crediya.jpa.mapper.UserEntityMapper;
import co.com.crediya.model.exceptions.EmailAlreadyRegisteredException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * DRIVEN ADAPTER: implementa el gateway UserRepository del dominio usando JPA.
 */
@Slf4j
@Repository
public class JPARepositoryAdapter extends AdapterOperations<User, UserEntity, Long, JPARepository>
        implements UserRepository {

    public JPARepositoryAdapter(JPARepository repository, ObjectMapper mapper) {
        super(repository, mapper, UserEntityMapper::toDomain);
    }

    @Override
    protected UserEntity toData(User user) {
        return UserEntityMapper.toEntity(user);
    }

    @Override
    @Transactional
    public User save(User user) {
        log.info("Guardando usuario en base de datos");
        try {
            User saved = super.save(user);
            log.info("Usuario guardado con id {}", saved.getIdUsuario());
            return saved;
        } catch (DataIntegrityViolationException e) {
            // Respaldo: la columna email es UNIQUE, por si dos registros llegan al mismo tiempo
            log.warn("Violación de integridad al guardar el usuario: {}", e.getMostSpecificCause().getMessage());
            throw new EmailAlreadyRegisteredException(user.getEmail());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        log.debug("Consultando si existe el correo {}", email);
        return repository.existsByEmail(email);
    }
}
