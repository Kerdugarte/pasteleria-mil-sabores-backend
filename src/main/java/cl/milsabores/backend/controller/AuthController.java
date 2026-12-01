package cl.milsabores.backend.controller;

import cl.milsabores.backend.dto.*;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.security.JwtService;
import cl.milsabores.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthController(UsuarioService usuarioService, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registrar(@Valid @RequestBody RegistroRequest datos) {
        return usuarioService.registrar(datos);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return jwtService.generar(usuarioService.autenticar(datos));
    }

    @PostMapping("/renovar")
    public LoginResponse renovar(Authentication autenticacion) {
        return jwtService.generar(usuarioService.buscarPorEmail(autenticacion.getName()));
    }
}
