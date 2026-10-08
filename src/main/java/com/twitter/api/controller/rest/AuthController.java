package com.twitter.api.controller.rest;

import com.twitter.api.business.logic.dto.AuthResponseDTO;
import com.twitter.api.business.logic.dto.LoginRequestDTO;
import com.twitter.api.business.logic.dto.RegisterRequestDTO;
import com.twitter.api.business.logic.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDTO registrar(@Valid @RequestBody RegisterRequestDTO request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public AuthResponseDTO iniciarSesion(@Valid @RequestBody LoginRequestDTO request) {
        return authService.iniciarSesion(request);
    }
}
