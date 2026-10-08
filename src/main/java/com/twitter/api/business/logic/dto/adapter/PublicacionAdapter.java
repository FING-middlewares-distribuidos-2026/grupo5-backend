package com.twitter.api.business.logic.dto.adapter;

import com.twitter.api.business.domain.entity.Publicacion;
import com.twitter.api.business.logic.dto.PublicacionDTO;
import org.springframework.stereotype.Component;

@Component
public class PublicacionAdapter extends BaseAdapter<Publicacion, PublicacionDTO> {

    private final UsuarioAdapter usuarioAdapter;
    private final ImagenAdapter imagenAdapter;

    public PublicacionAdapter(UsuarioAdapter usuarioAdapter, ImagenAdapter imagenAdapter) {
        this.usuarioAdapter = usuarioAdapter;
        this.imagenAdapter = imagenAdapter;
    }

    @Override
    public Publicacion toEntity(PublicacionDTO dto) {
        if (dto == null) {
            return null;
        }
        Publicacion publicacion = new Publicacion(dto.getTexto(),
                usuarioAdapter.toEntity(dto.getUsuario()), imagenAdapter.toEntity(dto.getImagen()));
        publicacion.setId(dto.getId());
        publicacion.setEliminado(dto.isEliminado());
        publicacion.setCreado(dto.getCreado());
        return publicacion;
    }

    @Override
    public PublicacionDTO toDTO(Publicacion publicacion) {
        return publicacion == null ? null : new PublicacionDTO(
                publicacion.getId(), publicacion.isEliminado(), publicacion.getTexto(), publicacion.getCreado(),
                usuarioAdapter.toDTO(publicacion.getUsuario()), imagenAdapter.toDTO(publicacion.getImagen()));
    }
}
