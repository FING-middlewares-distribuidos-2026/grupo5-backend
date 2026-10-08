package com.twitter.api.business.persistence.repository.jpa;

import com.twitter.api.business.persistence.repository.ImagenRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.context.annotation.Profile;

import com.twitter.api.business.domain.entity.Imagen;
import org.springframework.stereotype.Repository;

@Repository
@Profile("!cassandra")
public interface JpaImagenRepository extends ImagenRepository, JpaRepository<Imagen, String> {
}
