package com.twitter.api.infrastructure.cassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import com.twitter.api.business.domain.entity.Usuario;
import com.twitter.api.business.persistence.repository.UsuarioRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.util.*;
import java.nio.charset.StandardCharsets;
@Repository
@Profile("cassandra")
public class CassandraUsuarioRepository extends CassandraRepository<Usuario> implements UsuarioRepository {
    public CassandraUsuarioRepository(CqlSession session, ObjectMapper mapper) {
        super(session, mapper, Usuario.class, "usuarios");
    }
    private String emailId(String email) {
        return UUID.nameUUIDFromBytes(email.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)).toString();
    }
    @Override public <S extends Usuario> S saveAndFlush(S user) {
        user.setId(emailId(user.getEmail()));
        return super.saveAndFlush(user);
    }
    @Override public Optional<Usuario> findByEmailIgnoreCaseAndEliminadoFalse(String email) {
        return findById(emailId(email)).filter(user -> !user.isEliminado());
    }
    @Override public boolean existsByEmailIgnoreCaseAndEliminadoFalse(String email) {
        return findByEmailIgnoreCaseAndEliminadoFalse(email).isPresent();
    }
}
