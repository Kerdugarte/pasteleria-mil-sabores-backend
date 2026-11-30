package cl.milsabores.backend.model;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Embeddable
public class Entrega {
    @NotBlank @Size(max=80) private String nombre;
    @NotBlank @Pattern(regexp="\\+?[0-9 ()-]{8,20}") private String telefono;
    @NotBlank @Pattern(regexp="retiro|envio") private String tipo;
    @Size(max=150) private String direccion;
    @Size(max=80) private String comuna;
    @Size(max=20) private String codigo;
    @NotBlank @Pattern(regexp="efectivo|tarjeta") private String metodoPago;
}
