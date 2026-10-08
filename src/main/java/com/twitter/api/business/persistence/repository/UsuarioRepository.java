package com.twitter.api.business.persistence.repository;

import com.twitter.api.business.domain.entity.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends BaseRepository<Usuario> {
    Optional<Usuario> findByEmailIgnoreCaseAndEliminadoFalse(String email);
    boolean existsByEmailIgnoreCaseAndEliminadoFalse(String email);
}
