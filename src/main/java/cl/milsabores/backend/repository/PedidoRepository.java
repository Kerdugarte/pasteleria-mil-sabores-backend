package cl.milsabores.backend.repository;
import cl.milsabores.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PedidoRepository extends JpaRepository<Pedido, Long> { java.util.List<Pedido> findByEmailOrderByIdDesc(String email);
    java.util.Optional<Pedido> findByIntento(String intento);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Pedido p where p.id=:id")
    java.util.Optional<Pedido> bloquearPorId(@org.springframework.data.repository.query.Param("id") Long id);
    java.util.List<Pedido> findByEstadoAndPago(String estado, String pago);
    boolean existsByEmailAndEstadoNot(String email, String estado); }
