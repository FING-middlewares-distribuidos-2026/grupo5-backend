package com.twitter.api.business.persistence.repository.jpa;

import com.twitter.api.business.persistence.repository.PublicacionRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.context.annotation.Profile;

import com.twitter.api.business.domain.entity.Publicacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Profile("!cassandra")
public interface JpaPublicacionRepository extends PublicacionRepository, JpaRepository<Publicacion, String> {

    @Override
    @EntityGraph(attributePaths = {"usuario", "imagen"})
    Page<Publicacion> findByEliminadoFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "imagen"})
    Optional<Publicacion> findByIdAndEliminadoFalse(String id);
}
