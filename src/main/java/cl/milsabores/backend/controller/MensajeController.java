package cl.milsabores.backend.controller;
import cl.milsabores.backend.model.Mensaje;
import cl.milsabores.backend.repository.MensajeRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@RestController @RequestMapping("/api/v1/mensajes")
public class MensajeController {
    private final MensajeRepository mensajes;
    public MensajeController(MensajeRepository mensajes) {
        this.mensajes=mensajes;
    }
    @GetMapping public List<Mensaje> listar() {
        return mensajes.findAll(org.springframework.data.domain.Sort.by("id").descending());
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Mensaje crear(@Valid @RequestBody Mensaje mensaje) {
        mensaje.setId(null);
        mensaje.setLeido(false);
        mensaje.setFecha(java.time.LocalDateTime.now(java.time.ZoneId.of("America/Santiago")).format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
        return mensajes.save(mensaje);
    }
    @PutMapping("/{id}") public Mensaje lectura(@PathVariable Long id,@RequestBody Map<String,Boolean> datos) {
        Mensaje mensaje=mensajes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        mensaje.setLeido(Boolean.TRUE.equals(datos.get("leido")));
        return mensajes.save(mensaje);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!mensajes.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        mensajes.deleteById(id);
    }
}
