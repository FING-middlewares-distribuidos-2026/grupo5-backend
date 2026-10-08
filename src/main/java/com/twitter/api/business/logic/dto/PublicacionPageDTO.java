package com.twitter.api.business.logic.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PublicacionPageDTO(
        List<PublicacionDTO> contenido,
        int pagina,
        int tamanio,
        long totalElementos,
        int totalPaginas,
        boolean ultima
) {
    public static PublicacionPageDTO desde(Page<PublicacionDTO> pagina) {
        return new PublicacionPageDTO(pagina.getContent(), pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages(), pagina.isLast());
    }
}
