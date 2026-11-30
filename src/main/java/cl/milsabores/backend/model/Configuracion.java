package cl.milsabores.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Configuracion {
    @Id private String clave;
    private String valor;
}
