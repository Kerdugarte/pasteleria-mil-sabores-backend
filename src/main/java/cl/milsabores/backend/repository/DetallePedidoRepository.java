package cl.milsabores.backend.repository;
import cl.milsabores.backend.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> { java.util.List<DetallePedido> findByProductoId(Long id); }
