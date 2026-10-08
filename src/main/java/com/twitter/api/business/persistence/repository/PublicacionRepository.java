package com.twitter.api.business.persistence.repository;

import com.twitter.api.business.domain.entity.Publicacion;
import java.util.Optional;

public interface PublicacionRepository extends BaseRepository<Publicacion> {
    Optional<Publicacion> findByIdAndEliminadoFalse(String id);
}
