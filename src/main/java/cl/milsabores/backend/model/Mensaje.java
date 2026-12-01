package cl.milsabores.backend.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Mensaje {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=80) private String nombre;
    @NotBlank @Email @Size(max=255) private String correo;
    @Size(max=20) private String telefono;
    @NotBlank @Pattern(regexp="consulta|pedido|producto|otro") private String asunto;
    @NotBlank @Size(max=3000) @Column(length=3000) private String mensaje;
    private String fecha;
    private boolean leido;
}
