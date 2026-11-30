package cl.milsabores.backend.config;

import cl.milsabores.backend.dto.CrearUsuarioRequest;
import cl.milsabores.backend.model.Rol;
import cl.milsabores.backend.repository.UsuarioRepository;
import cl.milsabores.backend.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final String email;
    private final String password;

    public DatosIniciales(UsuarioRepository usuarioRepository, UsuarioService usuarioService,
                          @Value("${admin.email:}") String email,
                          @Value("${admin.password:}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.countByRol(Rol.ADMIN) == 0 && !email.isBlank() && !password.isBlank()) {
            usuarioService.crear(new CrearUsuarioRequest("Administrador", email, password, Rol.ADMIN));
        }
    }
}
