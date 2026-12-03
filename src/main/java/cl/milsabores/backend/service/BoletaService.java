package cl.milsabores.backend.service;

import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.BoletaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class BoletaService {
    private final BoletaRepository boletas;
    public BoletaService(BoletaRepository boletas) { this.boletas = boletas; }

    @Transactional
    public Boleta emitir(Pedido pedido) {
        if (!"entregado".equals(pedido.getEstado()) || !"pagado".equals(pedido.getPago()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La boleta requiere un pedido entregado y pagado");
        var existente = boletas.findByPedido_Id(pedido.getId());
        if (existente.isPresent()) return existente.get();
        Boleta boleta = new Boleta();
        boleta.setPedido(pedido);
        boleta.setUsuario(pedido.getUsuario());
        boleta.setCliente(pedido.getCliente());
        boleta.setEmail(pedido.getEmail());
        boleta.setFechaEmision(LocalDate.now(ZoneId.of("America/Santiago")));
        boleta.setMetodoPago(pedido.getEntrega().getMetodoPago());
        boleta.setSubtotal(pedido.getSubtotal());
        boleta.setPorcentaje(pedido.getPorcentaje());
        boleta.setDescuento(pedido.getDescuento());
        boleta.setCostoEnvio(pedido.getCostoEnvio());
        boleta.setTotal(pedido.getTotal());
        for (DetallePedido linea : pedido.getProductos()) {
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(linea.getProducto());
            detalle.setProductoIdOriginal(linea.getId());
            detalle.setNombre(linea.getNombre());
            detalle.setPrecioUnitario(linea.getPrecio());
            detalle.setCantidad(linea.getCantidad());
            detalle.setSubtotal(linea.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad())));
            boleta.getDetalles().add(detalle);
        }
        boletas.saveAndFlush(boleta);
        boleta.setNumero("BOL-" + String.format("%06d", boleta.getId()));
        return boleta;
    }

    @Transactional(readOnly = true)
    public List<Boleta> listar(String email, boolean personal) {
        return personal ? boletas.findByEmailOrderByIdDesc(email) : boletas.findAll(Sort.by("id").descending());
    }
    @Transactional(readOnly = true)
    public Boleta buscar(Long id, String email, boolean personal) {
        Boleta boleta = boletas.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));
        if (personal && (boleta.getUsuario() == null || !boleta.getEmail().equalsIgnoreCase(email)))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada");
        return boleta;
    }
    @Transactional(readOnly = true)
    public Boleta porPedido(Long id) {
        return boletas.findByPedido_Id(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Este pedido todavía no tiene boleta"));
    }
}
