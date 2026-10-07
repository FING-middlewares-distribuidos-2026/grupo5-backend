package com.plaza.api.infrastructure.cassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import com.plaza.api.business.domain.entity.Imagen;
import com.plaza.api.business.persistence.repository.ImagenRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
@Repository
@Profile("cassandra")
public class CassandraImagenRepository extends CassandraRepository<Imagen> implements ImagenRepository {
    public CassandraImagenRepository(CqlSession session, ObjectMapper mapper) {
        super(session, mapper, Imagen.class, "imagenes");
    }
}
