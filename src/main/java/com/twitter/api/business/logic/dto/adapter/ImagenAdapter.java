package com.twitter.api.business.logic.dto.adapter;

import com.twitter.api.business.domain.entity.Imagen;
import com.twitter.api.business.logic.dto.ImagenDTO;
import org.springframework.stereotype.Component;

@Component
public class ImagenAdapter extends BaseAdapter<Imagen, ImagenDTO> {

    @Override
    public Imagen toEntity(ImagenDTO dto) {
        if (dto == null) {
            return null;
        }
        Imagen imagen = new Imagen(dto.getRefS3(), dto.getContentType());
        imagen.setId(dto.getId());
        imagen.setEliminado(dto.isEliminado());
        imagen.setCreado(dto.getCreado());
        return imagen;
    }

    @Override
    public ImagenDTO toDTO(Imagen imagen) {
        return imagen == null ? null : new ImagenDTO(imagen.getId(), imagen.isEliminado(),
                imagen.getRefS3(), imagen.getContentType(), imagen.getCreado());
    }
}
