package cl.milsabores.backend.dto;

import jakarta.validation.constraints.*;

public record RegistroRequest(@NotBlank @Size(max = 255) String nombre, @NotBlank @Email @Size(max = 255) String email, @NotBlank @Size(max = 72) String password, @Past java.time.LocalDate fechaNacimiento) {
}
