package cl.milsabores.backend.controller;
import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.DireccionRepository;
import cl.milsabores.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@RestController @RequestMapping("/api/v1/cuenta")
public class CuentaController {
    private final DireccionRepository direcciones;
    private final UsuarioService usuarios;
    private final cl.milsabores.backend.repository.UsuarioRepository repositorio;
    public CuentaController(DireccionRepository direcciones,UsuarioService usuarios,cl.milsabores.backend.repository.UsuarioRepository repositorio) {
        this.direcciones=direcciones;
        this.usuarios=usuarios;
        this.repositorio=repositorio;
    }
    @GetMapping public Map<String,Object> obtener(Authentication auth) {
        Usuario usuario=usuarios.buscarPorEmail(auth.getName());
        return Map.of("direcciones",direcciones.findByUsuarioEmailOrderByIdDesc(auth.getName()),"metodoPago",usuario.getMetodoPago()==null?"efectivo":usuario.getMetodoPago());
    }
    @PutMapping("/metodo-pago") public void metodo(@RequestBody Map<String,String> datos,Authentication auth) {
        String metodo=datos.get("metodoPago");
        if (!List.of("efectivo","tarjeta").contains(metodo==null?"":metodo)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Método inválido");
        Usuario usuario=usuarios.buscarPorEmail(auth.getName());
        usuario.setMetodoPago(metodo);
        repositorio.save(usuario);
    }
    @PostMapping("/direcciones") @ResponseStatus(HttpStatus.CREATED)
    public Direccion crear(@Valid @RequestBody Direccion datos,Authentication auth) {
        datos.setId(null);
        datos.setUsuario(usuarios.buscarPorEmail(auth.getName()));
        return direcciones.save(datos);
    }
    private Direccion buscar(Long id,String email) {
        Direccion direccion=direcciones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!direccion.getUsuario().getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return direccion;
    }
    @PutMapping("/direcciones/{id}") public Direccion editar(@PathVariable Long id,@Valid @RequestBody Direccion datos,Authentication auth) {
        Direccion actual=buscar(id,auth.getName());
        actual.setNombre(datos.getNombre());
        actual.setDireccion(datos.getDireccion());
        actual.setComuna(datos.getComuna());
        actual.setTelefono(datos.getTelefono());
        return direcciones.save(actual);
    }
    @DeleteMapping("/direcciones/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id,Authentication auth) {
        direcciones.delete(buscar(id,auth.getName()));
    }
}
