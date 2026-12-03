package cl.milsabores.backend.service;
import cl.milsabores.backend.dto.CompraRequest;
import cl.milsabores.backend.dto.PedidoVendedorRequest;
import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
@Service
public class PedidoService {
    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final BoletaService boletas;
    public PedidoService(PedidoRepository pedidos, ProductoRepository productos, UsuarioRepository usuarios, BoletaService boletas) {
        this.pedidos=pedidos;
        this.productos=productos;
        this.usuarios=usuarios;
        this.boletas=boletas;
    }
    public List<Pedido> listar(String email, boolean personal) {
        return personal ? pedidos.findByEmailOrderByIdDesc(email) : pedidos.findAll(org.springframework.data.domain.Sort.by("id").descending());
    }
    public Pedido buscar(Long id, String email, boolean personal) {
        Pedido pedido=pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Pedido no encontrado"));
        if (personal && !pedido.getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Pedido no encontrado");
        return pedido;
    }
    public List<Usuario> clientesParaPedido() {
        return usuarios.findAll().stream().filter(u -> u.getRol() == Rol.CLIENTE)
            .sorted(Comparator.comparing(Usuario::getNombre)).toList();
    }
    @Transactional
    public Pedido registrarVendedor(PedidoVendedorRequest datos, String emailVendedor) {
        Usuario vendedor = usuarios.findByEmailIgnoreCase(emailVendedor)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (vendedor.getRol() != Rol.VENDEDOR && vendedor.getRol() != Rol.ADMIN)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (datos.clienteId() == null) return crearPedido(datos.compra(), null, "");
        Usuario cliente = usuarios.findById(datos.clienteId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        if (cliente.getRol() != Rol.CLIENTE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una cuenta de cliente");
        Usuario bloqueado = usuarios.bloquearPorEmail(cliente.getEmail()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        return crearPedido(datos.compra(), bloqueado, bloqueado.getEmail());
    }
    @Transactional
    public Pedido comprar(CompraRequest datos, String email) {
        if (datos.entrega().getTelefono() == null || datos.entrega().getTelefono().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa el teléfono de contacto");
        Usuario usuario=usuarios.bloquearPorEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (usuario.getRol()!=Rol.CLIENTE) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return crearPedido(datos, usuario, email);
    }
    private Pedido crearPedido(CompraRequest datos, Usuario usuario, String email) {
        Pedido existente=pedidos.findByIntento(datos.intento()).orElse(null);
        if (existente!=null) {
            if (!existente.getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Intento de compra ya utilizado");
            return existente;
        }
        Entrega entrega=datos.entrega();
        if ("envio".equals(entrega.getTipo()) && (entrega.getDireccion()==null || entrega.getDireccion().isBlank() || entrega.getComuna()==null || entrega.getComuna().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Completa la dirección y comuna");
        String codigo=entrega.getCodigo()==null ? "" : entrega.getCodigo().trim().toUpperCase(Locale.ROOT);
        if (!codigo.isEmpty() && !codigo.equals("DUOC40")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Código promocional inválido");
        entrega.setCodigo(codigo);
        Pedido pedido=new Pedido();
        pedido.setIntento(datos.intento());
        pedido.setUsuario(usuario);
        pedido.setCliente(usuario == null ? entrega.getNombre().trim() : usuario.getNombre());
        pedido.setEmail(email);
        pedido.setEntrega(entrega);
        pedido.setEstado("pendiente");
        pedido.setPago("pendiente");
        LocalDate hoy=LocalDate.now(ZoneId.of("America/Santiago"));
        pedido.setFechaRegistro(hoy);
        pedido.setFecha(hoy.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        BigDecimal subtotal=BigDecimal.ZERO;
        Set<Long> ids=new HashSet<>();
        for (CompraRequest.Linea linea:datos.productos().stream().sorted(Comparator.comparing(CompraRequest.Linea::id)).toList()) {
            if (!ids.add(linea.id())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Producto repetido");
            Producto producto=productos.bloquearPorId(linea.id()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Producto no disponible"));
            if (producto.getStock()<linea.cantidad()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente para "+producto.getNombre());
            DetallePedido detalle=new DetallePedido();
            detalle.setProducto(producto);
            detalle.setId(producto.getId());
            detalle.setNombre(producto.getNombre());
            detalle.setPrecio(producto.getPrecio());
            detalle.setCantidad(linea.cantidad());
            pedido.getProductos().add(detalle);
            subtotal=subtotal.add(producto.getPrecio().multiply(BigDecimal.valueOf(linea.cantidad())));
            producto.setStock(producto.getStock()-linea.cantidad());
        }
        int porcentaje=codigo.equals("DUOC40") ? 40 : usuario == null || pedidos.existsByEmailAndEstadoNot(email,"cancelado") ? 0 : 10;
        BigDecimal descuento=subtotal.multiply(BigDecimal.valueOf(porcentaje)).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP);
        BigDecimal envio="envio".equals(entrega.getTipo()) && subtotal.compareTo(BigDecimal.valueOf(60000))<=0 ? BigDecimal.valueOf(3000) : BigDecimal.ZERO;
        pedido.setSubtotal(subtotal);
        pedido.setPorcentaje(porcentaje);
        pedido.setDescuento(descuento);
        pedido.setCostoEnvio(envio);
        pedido.setTotal(subtotal.subtract(descuento).add(envio));
        pedidos.saveAndFlush(pedido);
        pedido.setNumero("PED-"+String.format("%06d",pedido.getId()));
        return pedido;
    }
    @Transactional
    public void completarBoletaHistorica(Long id) {
        Pedido pedido = pedidos.bloquearPorId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if ("entregado".equals(pedido.getEstado()) && "pagado".equals(pedido.getPago())) boletas.emitir(pedido);
    }
    @Transactional
    public Pedido cambiarEstado(Long id, String estado) {
        Pedido referencia=pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (referencia.getUsuario() != null) usuarios.bloquearPorEmail(referencia.getEmail()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Pedido pedido=pedidos.bloquearPorId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return actualizarEstadoBloqueado(pedido,estado);
    }
    private Pedido actualizarEstadoBloqueado(Pedido pedido,String estado) {
        if (estado==null || !List.of("pendiente","preparacion","listo","entregado","cancelado").contains(estado)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Estado inválido");
        String anterior=pedido.getEstado();
        if (anterior.equals(estado)) {
            if ("entregado".equals(estado) && "pagado".equals(pedido.getPago())) boletas.emitir(pedido);
            return pedido;
        }
        if (List.of("cancelado","entregado").contains(anterior)) throw new ResponseStatusException(HttpStatus.CONFLICT,"El pedido ya está finalizado");
        if (estado.equals("cancelado")) {
            for (DetallePedido linea:pedido.getProductos().stream().sorted(Comparator.comparing(DetallePedido::getId)).toList()) {
                if (linea.getProducto()!=null) {
                    Producto producto=productos.bloquearPorId(linea.getId()).orElse(null);
                    if (producto!=null) producto.setStock(producto.getStock()+linea.getCantidad());
                }
            }
        }
        pedido.setEstado(estado);
        if (estado.equals("entregado")) {
            pedido.setPago("pagado");
            boletas.emitir(pedido);
        }
        if (estado.equals("cancelado")) pedido.setPago("cancelado");
        return pedido;
    }
}
