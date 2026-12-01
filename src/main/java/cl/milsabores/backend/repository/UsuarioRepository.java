package cl.milsabores.backend.repository;

import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRol(Rol rol);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where lower(u.email) = lower(:email)")
    java.util.Optional<Usuario> bloquearPorEmail(@org.springframework.data.repository.query.Param("email") String email);
}

