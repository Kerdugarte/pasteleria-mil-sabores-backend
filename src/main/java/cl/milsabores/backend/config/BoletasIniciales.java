package cl.milsabores.backend.config;

import cl.milsabores.backend.repository.PedidoRepository;
import cl.milsabores.backend.service.PedidoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component @Order(3)
public class BoletasIniciales implements CommandLineRunner {
    private final PedidoRepository pedidos;
    private final PedidoService servicio;
    public BoletasIniciales(PedidoRepository pedidos, PedidoService servicio) {
        this.pedidos = pedidos; this.servicio = servicio;
    }
    @Override public void run(String... args) {
        // Completa ventas anteriores sin emitir boletas para pedidos pendientes o cancelados.
        for (var pedido : pedidos.findByEstadoAndPago("entregado", "pagado")) servicio.completarBoletaHistorica(pedido.getId());
    }
}
