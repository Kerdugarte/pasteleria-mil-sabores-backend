package cl.milsabores.backend.config;
import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class CatalogoInicial implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final ConfiguracionRepository configuracion;
    public CatalogoInicial(CategoriaRepository categorias,ProductoRepository productos,ConfiguracionRepository configuracion) {
        this.categorias=categorias;
        this.productos=productos;
        this.configuracion=configuracion;
    }
    @Override @Transactional
    public void run(String... args) {
        if (configuracion.existsById("catalogo-inicial")) return;
        Categoria c1=categorias.findAll().stream().filter(c -> c.getValor().equals("tortas-cuadradas")).findFirst().orElse(null);
        if (c1==null) {
            c1=new Categoria();
            c1.setNombre("Tortas cuadradas");
            c1.setValor("tortas-cuadradas");
            categorias.save(c1);
        }
        Categoria c2=categorias.findAll().stream().filter(c -> c.getValor().equals("tortas-circulares")).findFirst().orElse(null);
        if (c2==null) {
            c2=new Categoria();
            c2.setNombre("Tortas circulares");
            c2.setValor("tortas-circulares");
            categorias.save(c2);
        }
        Categoria c3=categorias.findAll().stream().filter(c -> c.getValor().equals("postres-individuales")).findFirst().orElse(null);
        if (c3==null) {
            c3=new Categoria();
            c3.setNombre("Postres individuales");
            c3.setValor("postres-individuales");
            categorias.save(c3);
        }
        Categoria c4=categorias.findAll().stream().filter(c -> c.getValor().equals("postres-sin-azucar")).findFirst().orElse(null);
        if (c4==null) {
            c4=new Categoria();
            c4.setNombre("Sin azúcar");
            c4.setValor("postres-sin-azucar");
            categorias.save(c4);
        }
        Categoria c5=categorias.findAll().stream().filter(c -> c.getValor().equals("pasteleria-tradicional")).findFirst().orElse(null);
        if (c5==null) {
            c5=new Categoria();
            c5.setNombre("Pastelería tradicional");
            c5.setValor("pasteleria-tradicional");
            categorias.save(c5);
        }
        Categoria c6=categorias.findAll().stream().filter(c -> c.getValor().equals("postres-sin-gluten")).findFirst().orElse(null);
        if (c6==null) {
            c6=new Categoria();
            c6.setNombre("Sin gluten");
            c6.setValor("postres-sin-gluten");
            categorias.save(c6);
        }
        Categoria c7=categorias.findAll().stream().filter(c -> c.getValor().equals("postres-veganos")).findFirst().orElse(null);
        if (c7==null) {
            c7=new Categoria();
            c7.setNombre("Veganos");
            c7.setValor("postres-veganos");
            categorias.save(c7);
        }
        Categoria c8=categorias.findAll().stream().filter(c -> c.getValor().equals("tortas-especiales")).findFirst().orElse(null);
        if (c8==null) {
            c8=new Categoria();
            c8.setNombre("Tortas especiales");
            c8.setValor("tortas-especiales");
            categorias.save(c8);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Cuadrada de Chocolate"))) {
            Producto p=new Producto();
            p.setNombre("Torta Cuadrada de Chocolate");
            p.setDescripcion("Bizcocho de chocolate suave y húmedo, con capas de ganache de chocolate y una delicada crema de cacao. Cubierta con crema de chocolate y decorada con rosetones y virutas, combina un sabor intenso con una textura cremosa.");
            p.setTamano("Mediana · 12 personas");
            p.setImagen("/img/Torta Cuadrada de Chocolate.png");
            p.setPrecio(new java.math.BigDecimal("45000"));
            p.setStock(10);
            p.setCategoria(c1);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Especial de Cumpleaños"))) {
            Producto p=new Producto();
            p.setNombre("Torta Especial de Cumpleaños");
            p.setDescripcion("Bizcocho de vainilla relleno con crema chantilly y mermelada de frutilla. Cubierta con una suave crema de vainilla y decorada con rosetones de crema y detalles de frutos rojos. Una torta de sabor dulce y frutal, pensada para acompañar una celebración de cumpleaños.");
            p.setTamano("Torta completa");
            p.setImagen("/img/Torta Especial de Cumpleaños.png");
            p.setPrecio(new java.math.BigDecimal("55000"));
            p.setStock(10);
            p.setCategoria(c8);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Circular de Vainilla"))) {
            Producto p=new Producto();
            p.setNombre("Torta Circular de Vainilla");
            p.setDescripcion("Capas de bizcocho de vainilla, rellenas con crema pastelera y mermelada de frambuesa. Una cobertura de crema chantilly y detalles de frutos rojos completan una combinación suave, dulce y ligeramente ácida.");
            p.setTamano("Grande · 20 personas");
            p.setImagen("/img/Torta Circular de Vainilla.png");
            p.setPrecio(new java.math.BigDecimal("40000"));
            p.setStock(4);
            p.setCategoria(c2);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Circular de Manjar"))) {
            Producto p=new Producto();
            p.setNombre("Torta Circular de Manjar");
            p.setDescripcion("Bizcocho de vainilla relleno con generosas capas de manjar y crema de vainilla. Cubierta con crema chantilly y decorada con hilos de manjar y pequeños merengues, ofrece una combinación dulce y cremosa.");
            p.setTamano("Grande · 20 personas");
            p.setImagen("/img/Torta Circular de Manjar.png");
            p.setPrecio(new java.math.BigDecimal("42000"));
            p.setStock(5);
            p.setCategoria(c2);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Mousse de Chocolate"))) {
            Producto p=new Producto();
            p.setNombre("Mousse de Chocolate");
            p.setDescripcion("Mousse de chocolate de textura ligera y aireada, con un centro de crema de cacao y una base de migas de bizcocho de chocolate. Se termina con virutas de chocolate y un toque de cacao para realzar su sabor. Presentación individual, vendida por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/Mousse de Chocolate.png");
            p.setPrecio(new java.math.BigDecimal("5000"));
            p.setStock(10);
            p.setCategoria(c3);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Tiramisú Clásico"))) {
            Producto p=new Producto();
            p.setNombre("Tiramisú Clásico");
            p.setDescripcion("Capas de bizcochos humedecidos en café, alternadas con una suave crema de mascarpone y vainilla. Su terminación de cacao en polvo aporta un contraste intenso al relleno cremoso. Un postre individual de sabor equilibrado entre café, cacao y crema, vendido por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/Tiramisú.png");
            p.setPrecio(new java.math.BigDecimal("5500"));
            p.setStock(10);
            p.setCategoria(c3);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Sin Azúcar de Naranja"))) {
            Producto p=new Producto();
            p.setNombre("Torta Sin Azúcar de Naranja");
            p.setDescripcion("Bizcocho de naranja aromatizado con ralladura cítrica, relleno con crema de naranja y una suave capa de queso crema. Su cobertura cremosa y decoración de naranja resaltan un sabor fresco y frutal. Propuesta de nuestra línea sin azúcar, elaborada con endulzante.");
            p.setTamano("Torta completa");
            p.setImagen("/img/Torta Sin Azúcar de Naranja.png");
            p.setPrecio(new java.math.BigDecimal("48000"));
            p.setStock(10);
            p.setCategoria(c4);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Cheesecake Sin Azúcar"))) {
            Producto p=new Producto();
            p.setNombre("Cheesecake Sin Azúcar");
            p.setDescripcion("Base de galleta con relleno cremoso de queso y vainilla, terminada con una cobertura de frutos rojos y un delicado toque de limón. La combinación del relleno suave y la fruta aporta un contraste dulce y ácido. Propuesta de nuestra línea sin azúcar, elaborada con endulzante.");
            p.setTamano("Torta completa");
            p.setImagen("/img/Cheesecake.png");
            p.setPrecio(new java.math.BigDecimal("47000"));
            p.setStock(10);
            p.setCategoria(c4);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Empanada de Manzana"))) {
            Producto p=new Producto();
            p.setNombre("Empanada de Manzana");
            p.setDescripcion("Masa horneada de textura dorada, rellena con manzanas cocidas, canela y un toque de vainilla. El relleno frutal y aromático contrasta con una cubierta ligeramente crujiente. Una opción de pastelería tradicional para acompañar el té o el café, vendida por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/empanada Manzana.png");
            p.setPrecio(new java.math.BigDecimal("3000"));
            p.setStock(10);
            p.setCategoria(c5);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Tarta de Santiago"))) {
            Producto p=new Producto();
            p.setNombre("Tarta de Santiago");
            p.setDescripcion("Tarta de almendras de textura húmeda, con notas de limón y canela. Se presenta sin relleno de crema, para destacar el sabor de la almendra, y se termina con una fina capa de azúcar flor. Una opción de sabor delicado de nuestra pastelería tradicional, vendida por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/Tarta de Santiago.png");
            p.setPrecio(new java.math.BigDecimal("6000"));
            p.setStock(10);
            p.setCategoria(c5);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Brownie Sin Gluten"))) {
            Producto p=new Producto();
            p.setNombre("Brownie Sin Gluten");
            p.setDescripcion("Brownie de chocolate de centro húmedo y bordes suaves, preparado con harina de arroz y una mezcla de cacao y chocolate. Se termina con una capa de ganache de chocolate para intensificar su sabor. Presentación individual de nuestra línea sin gluten, vendida por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/Brownie Sin Gluten.png");
            p.setPrecio(new java.math.BigDecimal("4000"));
            p.setStock(10);
            p.setCategoria(c6);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Pan Sin Gluten"))) {
            Producto p=new Producto();
            p.setNombre("Pan Sin Gluten");
            p.setDescripcion("Pan de miga suave elaborado con una mezcla de harinas de arroz y maíz, con notas de aceite de oliva y una corteza ligeramente dorada. No lleva relleno ni cobertura de crema y puede acompañarse con preparaciones dulces o saladas. Producto de nuestra línea sin gluten, vendido por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/Pan Sin Gluten.png");
            p.setPrecio(new java.math.BigDecimal("3500"));
            p.setStock(10);
            p.setCategoria(c6);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Vegana de Chocolate"))) {
            Producto p=new Producto();
            p.setNombre("Torta Vegana de Chocolate");
            p.setDescripcion("Bizcocho de chocolate elaborado con bebida vegetal, relleno con crema de cacao y una capa de mermelada de frambuesa. Su cobertura de ganache de chocolate con crema de coco aporta una textura suave y un sabor intenso, con un contraste frutal en cada porción.");
            p.setTamano("Torta completa");
            p.setImagen("/img/Torta Vegana de Chocolate.png");
            p.setPrecio(new java.math.BigDecimal("50000"));
            p.setStock(10);
            p.setCategoria(c7);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Galletas Veganas de Avena"))) {
            Producto p=new Producto();
            p.setNombre("Galletas Veganas de Avena");
            p.setDescripcion("Galleta de avena con trocitos de chocolate, notas de vainilla y un toque de canela. Elaborada con aceite de coco, combina bordes ligeramente crujientes y un centro suave. Se presenta sin relleno ni cobertura de crema, para destacar el sabor de la avena y el chocolate. Venta por unidad.");
            p.setTamano("Por unidad");
            p.setImagen("/img/Galletas Veganas de Avena.png");
            p.setPrecio(new java.math.BigDecimal("4500"));
            p.setStock(10);
            p.setCategoria(c7);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Cuadrada de Frutas"))) {
            Producto p=new Producto();
            p.setNombre("Torta Cuadrada de Frutas");
            p.setDescripcion("Bizcocho de vainilla relleno con crema pastelera y una mezcla de frutillas y duraznos. Su cobertura de crema batida y decoración de frutas aportan un toque fresco que equilibra el dulzor del relleno.");
            p.setTamano("Mediana · 12 personas");
            p.setImagen("/img/torta cuadrada de frutas.png");
            p.setPrecio(new java.math.BigDecimal("50000"));
            p.setStock(10);
            p.setCategoria(c1);
            productos.save(p);
        }
        if (productos.findAll().stream().noneMatch(p -> p.getNombre().equals("Torta Especial de Boda"))) {
            Producto p=new Producto();
            p.setNombre("Torta Especial de Boda");
            p.setDescripcion("Capas de bizcocho de vainilla rellenas con crema de chocolate blanco y una delicada compota de frambuesa. Su cobertura de crema de vainilla y decoración de rosetones en tonos claros le dan una presentación elegante. El relleno combina la suavidad del chocolate blanco con un toque frutal ligeramente ácido.");
            p.setTamano("Torta completa");
            p.setImagen("/img/Torta Especial de Boda.png");
            p.setPrecio(new java.math.BigDecimal("60000"));
            p.setStock(10);
            p.setCategoria(c8);
            productos.save(p);
        }
        Configuracion registro=new Configuracion();
        registro.setClave("catalogo-inicial");
        registro.setValor("cargado");
        configuracion.save(registro);
    }
}
