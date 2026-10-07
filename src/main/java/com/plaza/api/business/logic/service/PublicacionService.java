package com.plaza.api.business.logic.service;

import com.plaza.api.business.domain.entity.Imagen;
import com.plaza.api.business.domain.entity.Publicacion;
import com.plaza.api.business.domain.entity.Usuario;
import com.plaza.api.business.logic.dto.CrearPublicacionRequestDTO;
import com.plaza.api.business.logic.dto.ImagenRequestDTO;
import com.plaza.api.business.logic.dto.PublicacionDTO;
import com.plaza.api.business.logic.dto.PublicacionPageDTO;
import com.plaza.api.business.logic.dto.adapter.PublicacionAdapter;
import com.plaza.api.business.logic.error.ErrorServiceException;
import com.plaza.api.business.persistence.repository.PublicacionRepository;
import com.plaza.api.business.persistence.repository.UsuarioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class PublicacionService extends BaseService<Publicacion, PublicacionDTO> {

    private static final Set<String> CONTENT_TYPES_PERMITIDOS = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif");

    private final PublicacionRepository publicacionRepository;
    private final UsuarioRepository usuarioRepository;

    public PublicacionService(PublicacionRepository publicacionRepository,
                              UsuarioRepository usuarioRepository,
                              PublicacionAdapter publicacionAdapter) {
        super(publicacionRepository, publicacionAdapter);
        this.publicacionRepository = publicacionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public PublicacionPageDTO listar(int pagina, int tamanio) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanioSeguro = Math.min(Math.max(tamanio, 1), 100);
        var resultado = publicacionRepository.findByEliminadoFalse(
                        PageRequest.of(paginaSegura, tamanioSeguro,
                                Sort.by(Sort.Direction.DESC, "creado")
                                        .and(Sort.by(Sort.Direction.DESC, "id"))))
                .map(adaptador::toDTO);
        return PublicacionPageDTO.desde(resultado);
    }

    @Transactional(readOnly = true)
    public PublicacionDTO obtenerActiva(String id) {
        return adaptador.toDTO(buscarActiva(id));
    }

    @Transactional
    public PublicacionDTO crear(String usuarioId, CrearPublicacionRequestDTO request) {
        String texto = request.texto() == null ? "" : request.texto().trim();
        if (texto.isEmpty() && request.imagen() == null) {
            throw new ErrorServiceException(HttpStatus.BAD_REQUEST, "empty_post",
                    "La publicación debe tener texto o imagen.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(actual -> !actual.isEliminado())
                .orElseThrow(() -> new ErrorServiceException(HttpStatus.UNAUTHORIZED, "user_not_found",
                        "El usuario autenticado ya no existe."));
        Imagen imagen = crearImagen(request.imagen());
        Publicacion publicacion = new Publicacion(texto.isEmpty() ? null : texto, usuario, imagen);
        return adaptador.toDTO(publicacionRepository.save(publicacion));
    }

    @Transactional
    public void eliminar(String usuarioId, String publicacionId) {
        Publicacion publicacion = buscarActiva(publicacionId);
        if (!publicacion.getUsuario().getId().equals(usuarioId)) {
            throw new ErrorServiceException(HttpStatus.FORBIDDEN, "not_post_owner",
                    "Sólo el autor puede eliminar la publicación.");
        }
        publicacion.setEliminado(true);
    }

    private Publicacion buscarActiva(String id) {
        return publicacionRepository.findByIdAndEliminadoFalse(id)
                .orElseThrow(() -> new ErrorServiceException(HttpStatus.NOT_FOUND, "post_not_found",
                        "La publicación no existe."));
    }

    private Imagen crearImagen(ImagenRequestDTO request) {
        if (request == null) {
            return null;
        }
        String contentType = request.contentType().trim().toLowerCase(Locale.ROOT);
        if (!CONTENT_TYPES_PERMITIDOS.contains(contentType)) {
            throw new ErrorServiceException(HttpStatus.BAD_REQUEST, "invalid_image_type",
                    "La imagen debe ser JPG, PNG, WEBP o GIF.");
        }
        return new Imagen(request.refS3(), contentType);
    }
}
