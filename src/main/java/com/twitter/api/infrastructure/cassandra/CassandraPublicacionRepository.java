package com.twitter.api.infrastructure.cassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import com.twitter.api.business.domain.entity.Publicacion;
import com.twitter.api.business.persistence.repository.PublicacionRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.util.Optional;
@Repository
@Profile("cassandra")
public class CassandraPublicacionRepository extends CassandraRepository<Publicacion> implements PublicacionRepository {
    public CassandraPublicacionRepository(CqlSession session, ObjectMapper mapper) {
        super(session, mapper, Publicacion.class, "publicaciones");
    }
    @Override public Optional<Publicacion> findByIdAndEliminadoFalse(String id) {
        return findById(id).filter(post -> !post.isEliminado());
    }
}
