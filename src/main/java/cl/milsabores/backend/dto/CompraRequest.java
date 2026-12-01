package cl.milsabores.backend.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import cl.milsabores.backend.model.Entrega;
import java.util.List;
public record CompraRequest(@NotBlank @Size(max=80) String intento,
@NotEmpty @Size(max=100) List<@Valid Linea> productos, @NotNull @Valid Entrega entrega) {
    public record Linea(@NotNull Long id, @Min(1) @Max(10000) int cantidad) {
    }
}
