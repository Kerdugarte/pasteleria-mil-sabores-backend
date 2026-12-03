package cl.milsabores.backend;

import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.*;
import cl.milsabores.backend.service.*;
import cl.milsabores.backend.security.JwtService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @Transactional
class BoletaIntegrationTests {
    @Autowired PedidoRepository pedidos;
    @Autowired ProductoRepository productos;
    @Autowired CategoriaRepository categorias;
    @Autowired UsuarioRepository usuarios;
    @Autowired BoletaRepository boletas;
    @Autowired PedidoService servicio;
    @Autowired ProductoService catalogo;
    @Autowired EntityManager em;
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;

    private Usuario usuario(Rol rol) {
        Usuario u = new Usuario(); u.setNombre("Prueba boleta");
        u.setEmail(UUID.randomUUID() + "@example.com"); u.setPassword("solo-prueba"); u.setRol(rol);
        return usuarios.saveAndFlush(u);
    }
    private Pedido pedido(boolean registrado) {
        Categoria categoria = new Categoria(); categoria.setNombre("Prueba boleta"); categoria.setValor(UUID.randomUUID().toString()); categorias.saveAndFlush(categoria);
        Producto producto = new Producto(); producto.setCategoria(categoria); producto.setNombre("Torta original");
        producto.setDescripcion("Producto transaccional de prueba"); producto.setTamano("Mediano"); producto.setImagen("/img/prueba.png");
        producto.setStock(8); producto.setPrecio(new BigDecimal("10000")); productos.saveAndFlush(producto);
        Pedido p = new Pedido(); p.setIntento(UUID.randomUUID().toString()); p.setCliente("Cliente de prueba");
        p.setEmail(""); if (registrado) { Usuario u = usuario(Rol.CLIENTE); p.setUsuario(u); p.setEmail(u.getEmail()); }
        p.setEstado("pendiente"); p.setPago("pendiente"); p.setFechaRegistro(LocalDate.now()); p.setFecha("03-12-2026");
        p.setSubtotal(new BigDecimal("20000")); p.setPorcentaje(10); p.setDescuento(new BigDecimal("2000"));
        p.setCostoEnvio(BigDecimal.ZERO); p.setTotal(new BigDecimal("18000"));
        Entrega entrega = new Entrega(); entrega.setNombre(p.getCliente()); entrega.setTelefono(""); entrega.setTipo("retiro"); entrega.setMetodoPago("efectivo"); p.setEntrega(entrega);
        DetallePedido detalle = new DetallePedido(); detalle.setProducto(producto); detalle.setId(producto.getId()); detalle.setNombre(producto.getNombre()); detalle.setCantidad(2); detalle.setPrecio(producto.getPrecio()); p.getProductos().add(detalle);
        pedidos.saveAndFlush(p); p.setNumero("PED-PRUEBA-" + p.getId()); return p;
    }
    @Test void entregaEmiteUnaSolaBoletaConDetallesHistoricos() {
        Pedido p = pedido(true);
        assertTrue(boletas.findByPedido_Id(p.getId()).isEmpty());
        servicio.cambiarEstado(p.getId(), "entregado"); em.flush();
        Boleta primera = boletas.findByPedido_Id(p.getId()).orElseThrow();
        servicio.cambiarEstado(p.getId(), "entregado"); em.flush();
        assertEquals(primera.getId(), boletas.findByPedido_Id(p.getId()).orElseThrow().getId());
        assertTrue(primera.getNumero().startsWith("BOL-"));
        assertEquals(0, p.getTotal().compareTo(primera.getTotal()));
        assertEquals(1, primera.getDetalles().size());
        assertEquals(2, primera.getDetalles().get(0).getCantidad());
        assertEquals(0, new BigDecimal("20000").compareTo(primera.getDetalles().get(0).getSubtotal()));
        Long productoId = p.getProductos().get(0).getId();
        Producto producto = productos.findById(productoId).orElseThrow(); producto.setPrecio(new BigDecimal("30000")); producto.setNombre("Otro nombre"); em.flush();
        assertEquals("Torta original", primera.getDetalles().get(0).getNombre());
        catalogo.eliminar(productoId); em.flush(); em.clear();
        Boleta conservada = boletas.findById(primera.getId()).orElseThrow();
        assertNull(conservada.getDetalles().get(0).getProducto());
        assertEquals(productoId, conservada.getDetalles().get(0).getProductoIdOriginal());
        assertEquals("Torta original", conservada.getDetalles().get(0).getNombre());
        assertEquals(0, new BigDecimal("10000").compareTo(conservada.getDetalles().get(0).getPrecioUnitario()));
    }
    @Test void laBoletaIncluyeVariosProductosYConservaLosTotalesDelPedido() {
        Pedido p = pedido(false);
        Producto primero = p.getProductos().get(0).getProducto();
        Producto segundo = new Producto(); segundo.setCategoria(primero.getCategoria()); segundo.setNombre("Galletas");
        segundo.setDescripcion("Segundo producto de prueba"); segundo.setTamano("Unidad"); segundo.setImagen("/img/prueba.png"); segundo.setStock(4); segundo.setPrecio(new BigDecimal("1000")); productos.saveAndFlush(segundo);
        DetallePedido linea = new DetallePedido(); linea.setProducto(segundo); linea.setId(segundo.getId()); linea.setNombre(segundo.getNombre()); linea.setCantidad(3); linea.setPrecio(segundo.getPrecio());
        p.getProductos().add(linea); p.setSubtotal(new BigDecimal("23000")); p.setPorcentaje(0); p.setDescuento(BigDecimal.ZERO); p.setTotal(new BigDecimal("23000")); em.flush();
        servicio.cambiarEstado(p.getId(), "entregado"); em.flush();
        Boleta boleta = boletas.findByPedido_Id(p.getId()).orElseThrow();
        assertEquals(2, boleta.getDetalles().size());
        assertEquals(0, boleta.getDetalles().stream().map(DetalleBoleta::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(boleta.getSubtotal()));
        assertEquals(0, new BigDecimal("23000").compareTo(boleta.getTotal()));
    }
    @Test void canceladoNoEmiteBoletaYReponeStockUnaVez() {
        Pedido p = pedido(false); Long id = p.getProductos().get(0).getId();
        servicio.cambiarEstado(p.getId(), "cancelado"); servicio.cambiarEstado(p.getId(), "cancelado"); em.flush();
        assertTrue(boletas.findByPedido_Id(p.getId()).isEmpty());
        assertEquals(10, productos.findById(id).orElseThrow().getStock());
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> servicio.cambiarEstado(p.getId(), "entregado"));
    }
    @Test void sinCuentaPuedeTenerBoletaPeroNoPerteneceAOtroCliente() throws Exception {
        Pedido p = pedido(false); servicio.cambiarEstado(p.getId(), "entregado"); em.flush();
        Boleta boleta = boletas.findByPedido_Id(p.getId()).orElseThrow(); assertNull(boleta.getUsuario());
        String cliente = jwt.generar(usuario(Rol.CLIENTE)).token();
        mvc.perform(get("/api/v1/boletas/" + boleta.getId()).header("Authorization", "Bearer " + cliente)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/pedidos/" + p.getId() + "/boleta").header("Authorization", "Bearer " + cliente)).andExpect(status().isNotFound());
    }
    @Test void permisosDeConsultaYEmisionSeAplicanEnLaApi() throws Exception {
        Pedido p = pedido(true);
        String cliente = jwt.generar(p.getUsuario()).token();
        String vendedor = jwt.generar(usuario(Rol.VENDEDOR)).token();
        mvc.perform(get("/api/v1/pedidos/" + p.getId() + "/boleta").header("Authorization", "Bearer " + cliente)).andExpect(status().isNotFound());
        mvc.perform(put("/api/v1/pedidos/" + p.getId() + "/estado").header("Authorization", "Bearer " + vendedor).contentType("application/json").content("{\"estado\":\"entregado\"}")).andExpect(status().isForbidden());
        String admin = jwt.generar(usuario(Rol.ADMIN)).token();
        mvc.perform(put("/api/v1/pedidos/" + p.getId() + "/estado").header("Authorization", "Bearer " + admin).contentType("application/json").content("{\"estado\":\"entregado\"}")).andExpect(status().isOk());
        em.flush();
        Long id = boletas.findByPedido_Id(p.getId()).orElseThrow().getId();
        mvc.perform(get("/api/v1/boletas/" + id)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/boletas/" + id).header("Authorization", "Bearer " + cliente)).andExpect(status().isOk()).andExpect(jsonPath("$.detalles[0].cantidad").value(2));
        mvc.perform(get("/api/v1/pedidos/" + p.getId() + "/boleta").header("Authorization", "Bearer " + vendedor)).andExpect(status().isOk());
        String ajeno = jwt.generar(usuario(Rol.CLIENTE)).token();
        mvc.perform(get("/api/v1/boletas/" + id).header("Authorization", "Bearer " + ajeno)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/boletas").header("Authorization", "Bearer " + vendedor).contentType("application/json").content("{}")).andExpect(status().isForbidden());
    }
}
