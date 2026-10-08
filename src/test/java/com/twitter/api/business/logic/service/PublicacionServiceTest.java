package com.twitter.api.business.logic.service;

import com.twitter.api.business.domain.entity.Publicacion;
import com.twitter.api.business.domain.entity.Usuario;
import com.twitter.api.business.logic.dto.CrearPublicacionRequestDTO;
import com.twitter.api.business.logic.dto.ImagenRequestDTO;
import com.twitter.api.business.logic.dto.adapter.ImagenAdapter;
import com.twitter.api.business.logic.dto.adapter.PublicacionAdapter;
import com.twitter.api.business.logic.dto.adapter.UsuarioAdapter;
import com.twitter.api.business.logic.error.ErrorServiceException;
import com.twitter.api.business.persistence.repository.PublicacionRepository;
import com.twitter.api.business.persistence.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublicacionServiceTest {

    private PublicacionRepository publicaciones;
    private UsuarioRepository usuarios;
    private PublicacionService service;

    @BeforeEach
    void setUp() {
        publicaciones = mock(PublicacionRepository.class);
        usuarios = mock(UsuarioRepository.class);
        service = new PublicacionService(publicaciones, usuarios,
                new PublicacionAdapter(new UsuarioAdapter(), new ImagenAdapter()));
    }

    @Test
    void exigeTextoOImagen() {
        assertThatThrownBy(() -> service.crear("usuario", new CrearPublicacionRequestDTO("  ", null)))
                .isInstanceOf(ErrorServiceException.class)
                .hasMessage("La publicación debe tener texto o imagen.");
        verify(publicaciones, never()).save(any());
    }

    @Test
    void rechazaContentTypeFueraDeLaListaPermitida() {
        Usuario usuario = new Usuario("Ana", "ana@example.com", "hash");
        when(usuarios.findById("usuario")).thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> service.crear("usuario", new CrearPublicacionRequestDTO(
                null, new ImagenRequestDTO("posts/a.svg", "image/svg+xml"))))
                .isInstanceOf(ErrorServiceException.class)
                .hasMessage("La imagen debe ser JPG, PNG, WEBP o GIF.");
    }

    @Test
    void soloElAutorPuedeEliminar() {
        Usuario autor = new Usuario("Ana", "ana@example.com", "hash");
        autor.setId("autor");
        Publicacion publicacion = new Publicacion("hola", autor, null);
        when(publicaciones.findByIdAndEliminadoFalse("post")).thenReturn(Optional.of(publicacion));

        assertThatThrownBy(() -> service.eliminar("otro-usuario", "post"))
                .isInstanceOf(ErrorServiceException.class)
                .hasMessage("Sólo el autor puede eliminar la publicación.");
    }
}
