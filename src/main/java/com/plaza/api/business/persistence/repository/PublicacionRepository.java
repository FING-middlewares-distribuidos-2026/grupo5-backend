package com.plaza.api.business.persistence.repository;

import com.plaza.api.business.domain.entity.Publicacion;
import java.util.Optional;

public interface PublicacionRepository extends BaseRepository<Publicacion> {
    Optional<Publicacion> findByIdAndEliminadoFalse(String id);
}
