package cl.milsabores.backend.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, nullable=false) private String intento;
    @Column(unique=true) private String numero;
    @ManyToOne(optional=false) @com.fasterxml.jackson.annotation.JsonIgnore private Usuario usuario;
    private String cliente;
    private String email;
    private String fecha;
    private java.time.LocalDate fechaRegistro;
    private java.math.BigDecimal subtotal;
    private int porcentaje;
    private java.math.BigDecimal descuento;
    private java.math.BigDecimal costoEnvio;
    private java.math.BigDecimal total;
    private String estado;
    private String pago;
    @Embedded private Entrega entrega;
    @OneToMany(fetch=FetchType.EAGER, cascade=CascadeType.ALL, orphanRemoval=true)
    @JoinColumn(name="pedido_id")
    private java.util.List<DetallePedido> productos = new java.util.ArrayList<>();
}
