package com.twitter.api.controller.rest;

import com.twitter.api.business.logic.dto.CrearPublicacionRequestDTO;
import com.twitter.api.business.logic.dto.PublicacionDTO;
import com.twitter.api.business.logic.dto.PublicacionPageDTO;
import com.twitter.api.business.logic.service.PublicacionService;
import com.twitter.api.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/publicaciones")
public class PublicacionRestController {

    private final PublicacionService publicacionService;

    public PublicacionRestController(PublicacionService publicacionService) {
        this.publicacionService = publicacionService;
    }

    @GetMapping
    public PublicacionPageDTO listar(@RequestParam(defaultValue = "0") int pagina,
                                     @RequestParam(defaultValue = "20") int tamanio) {
        return publicacionService.listar(pagina, tamanio);
    }

    @GetMapping("/{id}")
    public PublicacionDTO obtener(@PathVariable String id) {
        return publicacionService.obtenerActiva(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublicacionDTO crear(@AuthenticationPrincipal UserPrincipal principal,
                                @Valid @RequestBody CrearPublicacionRequestDTO request) {
        return publicacionService.crear(principal.getUserId(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal UserPrincipal principal, @PathVariable String id) {
        publicacionService.eliminar(principal.getUserId(), id);
    }
}
