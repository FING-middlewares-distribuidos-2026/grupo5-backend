package com.plaza.api.business.persistence.repository;

import com.plaza.api.business.domain.entity.Usuario;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends BaseRepository<Usuario> {

    Optional<Usuario> findByEmailIgnoreCaseAndEliminadoFalse(String email);

    boolean existsByEmailIgnoreCaseAndEliminadoFalse(String email);
}
