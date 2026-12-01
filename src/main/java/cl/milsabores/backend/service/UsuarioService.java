package cl.milsabores.backend.service;

import cl.milsabores.backend.dto.*;
import cl.milsabores.backend.model.Rol;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
    }

    @org.springframework.transaction.annotation.Transactional
    public Usuario registrar(RegistroRequest datos) {
        Usuario usuario = crear(new CrearUsuarioRequest(datos.nombre(), datos.email(), datos.password(), Rol.CLIENTE));
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        return usuarioRepository.save(usuario);
    }

    public Usuario crear(CrearUsuarioRequest datos) {
        String email = datos.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera el límite de 72 bytes");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setRol(datos.rol());
        try {
            return usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
    }

    public Usuario autenticar(LoginRequest datos) {
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(datos.email().trim()).orElse(null);
        if (usuario == null || !passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        return usuario;
    }

    public Usuario actualizar(Long id, EditarUsuarioRequest datos, String emailActivo) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getEmail().equalsIgnoreCase(emailActivo) && datos.rol() != usuario.getRol()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol");
        }
        if (usuario.getRol() == Rol.ADMIN && datos.rol() != Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe quedar al menos un administrador");
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setRol(datos.rol());
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarPerfil(String email, PerfilRequest datos) {
        Usuario usuario = buscarPorEmail(email);
        usuario.setNombre(datos.nombre().trim());
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id, String emailActivo) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getEmail().equalsIgnoreCase(emailActivo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta desde administración");
        }
        if (usuario.getRol() == Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe quedar al menos un administrador");
        }
        usuarioRepository.delete(usuario);
    }
}
