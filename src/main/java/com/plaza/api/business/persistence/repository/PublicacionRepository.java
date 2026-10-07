package com.plaza.api.business.persistence.repository;

import com.plaza.api.business.domain.entity.Publicacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PublicacionRepository extends BaseRepository<Publicacion> {

    @Override
    @EntityGraph(attributePaths = {"usuario", "imagen"})
    Page<Publicacion> findByEliminadoFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "imagen"})
    Optional<Publicacion> findByIdAndEliminadoFalse(String id);
}
