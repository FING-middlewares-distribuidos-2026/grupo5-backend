package com.twitter.api.business.persistence.repository.jpa;

import com.twitter.api.business.persistence.repository.UsuarioRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.context.annotation.Profile;

import com.twitter.api.business.domain.entity.Usuario;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Profile("!cassandra")
public interface JpaUsuarioRepository extends UsuarioRepository, JpaRepository<Usuario, String> {

    Optional<Usuario> findByEmailIgnoreCaseAndEliminadoFalse(String email);

    boolean existsByEmailIgnoreCaseAndEliminadoFalse(String email);
}
