package cl.milsabores.backend.controller;
import cl.milsabores.backend.dto.CompraRequest;
import cl.milsabores.backend.dto.PedidoVendedorRequest;
import cl.milsabores.backend.model.Pedido;
import cl.milsabores.backend.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final PedidoService servicio;
    private final cl.milsabores.backend.service.BoletaService boletas;
    public PedidoController(PedidoService servicio, cl.milsabores.backend.service.BoletaService boletas) {
        this.servicio=servicio;
        this.boletas=boletas;
    }
    private boolean cliente(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_CLIENTE"));
    }
    @GetMapping public List<Pedido> listar(Authentication auth) {
        return servicio.listar(auth.getName(),cliente(auth));
    }
    @GetMapping("/{id}") public Pedido buscar(@PathVariable Long id, Authentication auth) {
        return servicio.buscar(id,auth.getName(),cliente(auth));
    }
    @GetMapping("/{id}/boleta")
    public cl.milsabores.backend.model.Boleta boleta(@PathVariable Long id, Authentication auth) {
        servicio.buscar(id, auth.getName(), cliente(auth));
        return boletas.porPedido(id);
    }
    @PostMapping @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Pedido comprar(@Valid @RequestBody CompraRequest datos, Authentication auth) {
        return servicio.comprar(datos,auth.getName());
    }
    public record ClientePedido(Long id, String nombre, String email) {}
    @GetMapping("/clientes")
    public List<ClientePedido> clientes() {
        return servicio.clientesParaPedido().stream()
            .map(u -> new ClientePedido(u.getId(), u.getNombre(), u.getEmail())).toList();
    }
    @PostMapping("/mostrador") @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Pedido registrar(@Valid @RequestBody PedidoVendedorRequest datos, Authentication auth) {
        return servicio.registrarVendedor(datos, auth.getName());
    }
    @PutMapping("/{id}/estado") public Pedido estado(@PathVariable Long id,@RequestBody Map<String,String> datos) {
        return servicio.cambiarEstado(id,datos.get("estado"));
    }
}
