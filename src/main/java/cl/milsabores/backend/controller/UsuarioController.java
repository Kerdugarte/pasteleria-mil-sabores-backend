package cl.milsabores.backend.controller;

import cl.milsabores.backend.dto.*;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    public Usuario buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@Valid @RequestBody CrearUsuarioRequest datos) {
        return usuarioService.crear(datos);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody EditarUsuarioRequest datos,
                              Authentication autenticacion) {
        return usuarioService.actualizar(id, datos, autenticacion.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication autenticacion) {
        usuarioService.eliminar(id, autenticacion.getName());
    }

    @GetMapping("/mi-perfil")
    public Usuario miPerfil(Authentication autenticacion) {
        return usuarioService.buscarPorEmail(autenticacion.getName());
    }

    @PutMapping("/mi-perfil")
    public Usuario actualizarPerfil(@Valid @RequestBody PerfilRequest datos, Authentication autenticacion) {
        return usuarioService.actualizarPerfil(autenticacion.getName(), datos);
    }
}
