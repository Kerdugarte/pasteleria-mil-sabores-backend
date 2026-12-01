package cl.milsabores.backend.dto;

import jakarta.validation.constraints.*;

public record PerfilRequest(@NotBlank @Size(max = 255) String nombre) {
}
