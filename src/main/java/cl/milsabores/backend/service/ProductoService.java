package cl.milsabores.backend.service;

import cl.milsabores.backend.model.Categoria;
import cl.milsabores.backend.model.Producto;
import cl.milsabores.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final cl.milsabores.backend.repository.DetalleBoletaRepository detallesBoleta;
    private final cl.milsabores.backend.repository.DetallePedidoRepository detalles;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaService categoriaService, cl.milsabores.backend.repository.DetallePedidoRepository detalles, cl.milsabores.backend.repository.DetalleBoletaRepository detallesBoleta) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.detalles=detalles;
        this.detallesBoleta=detallesBoleta;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"));
    }

    public Producto guardar(Producto producto) {
        Categoria categoria = buscarCategoria(producto);
        producto.setId(null);
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, Producto datos) {
        Producto producto = buscarPorId(id);
        Categoria categoria = buscarCategoria(datos);

        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setTamano(datos.getTamano());
        producto.setImagen(datos.getImagen());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    @org.springframework.transaction.annotation.Transactional
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        for (var detalle:detalles.findByProductoId(id)) detalle.setProducto(null);
        for (var detalle:detallesBoleta.findByProductoId(id)) detalle.setProducto(null);
        productoRepository.delete(producto);
    }

    private Categoria buscarCategoria(Producto producto) {
        if (producto.getCategoria() == null || producto.getCategoria().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Indica el ID de la categoría del producto");
        }
        return categoriaService.buscarPorId(producto.getCategoria().getId());
    }
}
