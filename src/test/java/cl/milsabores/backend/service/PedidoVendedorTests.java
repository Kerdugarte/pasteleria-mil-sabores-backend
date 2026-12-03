package cl.milsabores.backend.service;

import cl.milsabores.backend.dto.*;
import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PedidoVendedorTests {
    @Test
    void registraParaElClienteCalculandoPrecioYStockSinMarcarloPagado() {
        var pedidos = mock(PedidoRepository.class);
        var productos = mock(ProductoRepository.class);
        var usuarios = mock(UsuarioRepository.class);
        var servicio = new PedidoService(pedidos, productos, usuarios, mock(BoletaService.class));
        var vendedor = new Usuario(); vendedor.setRol(Rol.VENDEDOR);
        var cliente = new Usuario(); cliente.setId(7L); cliente.setEmail("cliente@example.com"); cliente.setNombre("Cliente"); cliente.setRol(Rol.CLIENTE);
        var producto = new Producto(); producto.setId(1L); producto.setNombre("Torta"); producto.setPrecio(new BigDecimal("10000")); producto.setStock(5);
        when(usuarios.findByEmailIgnoreCase("vendedor@example.com")).thenReturn(Optional.of(vendedor));
        when(usuarios.findById(7L)).thenReturn(Optional.of(cliente));
        when(usuarios.bloquearPorEmail(cliente.getEmail())).thenReturn(Optional.of(cliente));
        when(productos.bloquearPorId(1L)).thenReturn(Optional.of(producto));
        when(pedidos.findByIntento("intento-prueba")).thenReturn(Optional.empty());
        when(pedidos.saveAndFlush(any(Pedido.class))).thenAnswer(llamada -> { Pedido pedido = llamada.getArgument(0); pedido.setId(10L); return pedido; });
        var entrega = new Entrega(); entrega.setNombre("Cliente"); entrega.setTelefono("912345678"); entrega.setTipo("retiro"); entrega.setMetodoPago("efectivo");
        var compra = new CompraRequest("intento-prueba", List.of(new CompraRequest.Linea(1L, 2)), entrega);
        var resultado = servicio.registrarVendedor(new PedidoVendedorRequest(7L, compra), "vendedor@example.com");
        assertSame(cliente, resultado.getUsuario());
        assertEquals(cliente.getEmail(), resultado.getEmail());
        assertEquals(0, new BigDecimal("18000").compareTo(resultado.getTotal()));
        assertEquals(3, producto.getStock());
        assertEquals("pendiente", resultado.getEstado());
        assertEquals("pendiente", resultado.getPago());
    }

    @Test
    void registraSinCuentaSinCrearUsuarioNiAplicarPrimeraCompra() {
        var pedidos = mock(PedidoRepository.class);
        var productos = mock(ProductoRepository.class);
        var usuarios = mock(UsuarioRepository.class);
        var servicio = new PedidoService(pedidos, productos, usuarios, mock(BoletaService.class));
        var vendedor = new Usuario(); vendedor.setRol(Rol.VENDEDOR);
        var cliente = new Usuario(); cliente.setId(7L); cliente.setEmail("cliente@example.com"); cliente.setNombre("Cliente"); cliente.setRol(Rol.CLIENTE);
        var producto = new Producto(); producto.setId(1L); producto.setNombre("Torta"); producto.setPrecio(new BigDecimal("10000")); producto.setStock(5);
        when(usuarios.findByEmailIgnoreCase("vendedor@example.com")).thenReturn(Optional.of(vendedor));
        when(usuarios.findById(7L)).thenReturn(Optional.of(cliente));
        when(usuarios.bloquearPorEmail(cliente.getEmail())).thenReturn(Optional.of(cliente));
        when(productos.bloquearPorId(1L)).thenReturn(Optional.of(producto));
        when(pedidos.findByIntento("intento-prueba")).thenReturn(Optional.empty());
        when(pedidos.saveAndFlush(any(Pedido.class))).thenAnswer(llamada -> { Pedido pedido = llamada.getArgument(0); pedido.setId(10L); return pedido; });
        var entrega = new Entrega(); entrega.setNombre("Cliente"); entrega.setTelefono(""); entrega.setTipo("retiro"); entrega.setMetodoPago("efectivo");
        var compra = new CompraRequest("intento-prueba", List.of(new CompraRequest.Linea(1L, 2)), entrega);
        var resultado = servicio.registrarVendedor(new PedidoVendedorRequest(null, compra), "vendedor@example.com");
        assertNull(resultado.getUsuario());
        assertEquals("Cliente", resultado.getCliente());
        verify(usuarios, never()).save(any());
        assertEquals("", resultado.getEmail());
        assertEquals(0, new BigDecimal("20000").compareTo(resultado.getTotal()));
        assertEquals(3, producto.getStock());
        assertEquals("pendiente", resultado.getEstado());
        assertEquals("pendiente", resultado.getPago());
    }

    @Test
    void unClienteNoPuedeUsarElRegistroDelVendedor() {
        var usuarios = mock(UsuarioRepository.class);
        var pedidos = mock(PedidoRepository.class);
        var cliente = new Usuario(); cliente.setRol(Rol.CLIENTE);
        when(usuarios.findByEmailIgnoreCase("cliente@example.com")).thenReturn(Optional.of(cliente));
        var servicio = new PedidoService(pedidos, mock(ProductoRepository.class), usuarios, mock(BoletaService.class));
        var error = assertThrows(ResponseStatusException.class,
            () -> servicio.registrarVendedor(new PedidoVendedorRequest(7L, null), "cliente@example.com"));
        assertEquals(403, error.getStatusCode().value());
        verifyNoInteractions(pedidos);
    }
}
