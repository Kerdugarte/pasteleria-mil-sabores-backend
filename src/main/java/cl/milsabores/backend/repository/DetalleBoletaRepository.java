package cl.milsabores.backend.repository;
import cl.milsabores.backend.model.DetalleBoleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {
    List<DetalleBoleta> findByProductoId(Long id);
}
