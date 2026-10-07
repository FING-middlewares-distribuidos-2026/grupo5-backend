package com.plaza.api.business.logic.service;

import com.plaza.api.business.domain.entity.Usuario;
import com.plaza.api.business.logic.dto.UsuarioDTO;
import com.plaza.api.business.logic.dto.adapter.UsuarioAdapter;
import com.plaza.api.business.logic.error.ErrorServiceException;
import com.plaza.api.business.persistence.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService extends BaseService<Usuario, UsuarioDTO> {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, UsuarioAdapter usuarioAdapter) {
        super(usuarioRepository, usuarioAdapter);
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public UsuarioDTO obtenerActual(String usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .filter(usuario -> !usuario.isEliminado())
                .map(adaptador::toDTO)
                .orElseThrow(() -> new ErrorServiceException(HttpStatus.UNAUTHORIZED, "user_not_found",
                        "El usuario autenticado ya no existe."));
    }
}
