package cl.milsabores.backend.dto;

import cl.milsabores.backend.model.Usuario;

public record LoginResponse(String token, String tipo, long expiraEn, Usuario usuario) {
}
