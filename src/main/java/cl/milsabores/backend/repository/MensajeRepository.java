package cl.milsabores.backend.repository;
import cl.milsabores.backend.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {  }
