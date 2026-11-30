package cl.milsabores.backend.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Direccion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(optional = false) private Usuario usuario;
    @NotBlank @Size(max=80) private String nombre;
    @NotBlank @Size(max=150) private String direccion;
    @NotBlank @Size(max=80) private String comuna;
    @NotBlank @Pattern(regexp="\\+?[0-9 ()-]{8,20}") private String telefono;
}
