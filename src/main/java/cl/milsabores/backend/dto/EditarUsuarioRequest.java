package cl.milsabores.backend.dto;

import jakarta.validation.constraints.*;
import cl.milsabores.backend.model.Rol;

public record EditarUsuarioRequest(@NotBlank @Size(max = 255) String nombre, @NotNull Rol rol) {
}
