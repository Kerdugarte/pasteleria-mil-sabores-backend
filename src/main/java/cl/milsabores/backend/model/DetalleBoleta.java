package cl.milsabores.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

@Getter @Setter @Entity @Table(name = "detalle_boleta")
public class DetalleBoleta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JsonIgnore private Producto producto;
    private Long productoIdOriginal;
    private String nombre;
    private Integer cantidad;
    @Column(precision = 19, scale = 2) private BigDecimal precioUnitario;
    @Column(precision = 19, scale = 2) private BigDecimal subtotal;
}
