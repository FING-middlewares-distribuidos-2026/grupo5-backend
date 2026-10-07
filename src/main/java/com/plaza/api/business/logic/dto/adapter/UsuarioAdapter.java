package com.plaza.api.business.logic.dto.adapter;

import com.plaza.api.business.domain.entity.Usuario;
import com.plaza.api.business.logic.dto.UsuarioDTO;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAdapter extends BaseAdapter<Usuario, UsuarioDTO> {

    @Override
    public Usuario toEntity(UsuarioDTO dto) {
        if (dto == null) {
            return null;
        }
        Usuario usuario = new Usuario(dto.getNombre(), dto.getEmail(), "");
        usuario.setId(dto.getId());
        usuario.setEliminado(dto.isEliminado());
        return usuario;
    }

    @Override
    public UsuarioDTO toDTO(Usuario usuario) {
        return usuario == null ? null : new UsuarioDTO(
                usuario.getId(), usuario.isEliminado(), usuario.getNombre(), usuario.getEmail());
    }
}
