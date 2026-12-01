package cl.milsabores.backend.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    @Size(max = 255)
    private String nombre;

    @NotBlank
    @Column(nullable = false, length = 3000)
    @Size(max = 3000)
    private String descripcion;

    @NotBlank
    @Column(nullable = false)
    @Size(max = 255)
    private String tamano;

    @NotBlank
    @Column(nullable = false, length = 1000)
    @Size(max = 1000)
    private String imagen;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer stock;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
}
