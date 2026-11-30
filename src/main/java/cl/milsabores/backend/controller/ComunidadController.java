package cl.milsabores.backend.controller;
import cl.milsabores.backend.model.Receta;
import cl.milsabores.backend.repository.RecetaRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/recetas")
public class ComunidadController {
    private final RecetaRepository recetas;
    public ComunidadController(RecetaRepository recetas) {
        this.recetas=recetas;
    }
    @GetMapping public List<Receta> listar() {
        return recetas.findAll(org.springframework.data.domain.Sort.by("id").descending());
    }
    @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Receta crear(@Valid @RequestBody Receta receta) {
        receta.setId(null);
        return recetas.save(receta);
    }
}
