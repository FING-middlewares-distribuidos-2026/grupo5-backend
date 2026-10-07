package com.plaza.api.controller.rest;

import com.plaza.api.business.logic.dto.UsuarioDTO;
import com.plaza.api.business.logic.service.UsuarioService;
import com.plaza.api.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioRestController {

    private final UsuarioService usuarioService;

    public UsuarioRestController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public UsuarioDTO actual(@AuthenticationPrincipal UserPrincipal principal) {
        return usuarioService.obtenerActual(principal.getUserId());
    }
}
