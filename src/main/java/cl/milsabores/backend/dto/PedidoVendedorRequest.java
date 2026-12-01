package cl.milsabores.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record PedidoVendedorRequest(Long clienteId, @NotNull @Valid CompraRequest compra) {
}
