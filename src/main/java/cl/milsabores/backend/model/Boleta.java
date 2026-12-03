package cl.milsabores.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @Entity
public class Boleta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true) private String numero;
    @OneToOne(optional = false) @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    @JsonIgnore private Pedido pedido;
    @ManyToOne @JsonIgnore private Usuario usuario;
    @Column(nullable = false) private LocalDate fechaEmision;
    private String cliente;
    @JsonIgnore private String email;
    private String metodoPago;
    @Column(precision = 19, scale = 2) private BigDecimal subtotal;
    private int porcentaje;
    @Column(precision = 19, scale = 2) private BigDecimal descuento;
    @Column(precision = 19, scale = 2) private BigDecimal costoEnvio;
    @Column(precision = 19, scale = 2) private BigDecimal total;
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "boleta_id", nullable = false)
    private List<DetalleBoleta> detalles = new ArrayList<>();
    public Long getPedidoId() { return pedido.getId(); }
    public String getPedidoNumero() { return pedido.getNumero(); }
}
