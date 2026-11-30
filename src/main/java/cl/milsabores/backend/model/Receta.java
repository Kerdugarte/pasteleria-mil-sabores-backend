package cl.milsabores.backend.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Receta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=80) private String autor;
    @NotBlank @Size(max=120) private String titulo;
    @NotBlank @Pattern(regexp="Fácil|Media|Avanzada") private String dificultad;
    @NotBlank @Size(max=3000) @Column(length=3000) private String contenido;
}
