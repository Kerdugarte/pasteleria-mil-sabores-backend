package cl.milsabores.backend.dto;

import jakarta.validation.constraints.*;
import cl.milsabores.backend.model.Rol;

public record CrearUsuarioRequest(@NotBlank @Size(max = 255) String nombre, @NotBlank @Email @Size(max = 255) String email, @NotBlank @Size(max = 72) String password, @NotNull Rol rol) {
}
