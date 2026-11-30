package cl.milsabores.backend.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class DetallePedido {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long detalleId;
    @ManyToOne @JoinColumn(name="producto_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Producto producto;
    private Long id;
    private String nombre;
    private BigDecimal precio;
    private Integer cantidad;
}
