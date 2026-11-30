package cl.milsabores.backend.repository;
import cl.milsabores.backend.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RecetaRepository extends JpaRepository<Receta, Long> {  }
