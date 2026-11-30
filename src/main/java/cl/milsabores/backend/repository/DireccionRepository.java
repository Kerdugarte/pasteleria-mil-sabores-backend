package cl.milsabores.backend.repository;
import cl.milsabores.backend.model.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DireccionRepository extends JpaRepository<Direccion, Long> { java.util.List<Direccion> findByUsuarioEmailOrderByIdDesc(String email); }
