package cl.milsabores.backend.controller;
import cl.milsabores.backend.model.Boleta;
import cl.milsabores.backend.service.BoletaService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/v1/boletas")
public class BoletaController {
    private final BoletaService servicio;
    public BoletaController(BoletaService servicio) { this.servicio = servicio; }
    private boolean cliente(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_CLIENTE"));
    }
    @GetMapping public List<Boleta> listar(Authentication auth) {
        return servicio.listar(auth.getName(), cliente(auth));
    }
    @GetMapping("/{id}") public Boleta buscar(@PathVariable Long id, Authentication auth) {
        return servicio.buscar(id, auth.getName(), cliente(auth));
    }
}
