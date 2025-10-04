package miumg.edu.gt.proyectotiendalafelicidad.igu.Formulario.Class;

import java.util.List;
import java.util.stream.Collectors;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import miumg.edu.gt.proyectotiendalafelicidad.DetalleCompraJpaController;
import miumg.edu.gt.proyectotiendalafelicidad.ProductoJpaController;
import miumg.edu.gt.proyectotiendalafelicidad.db.Categoria;
import miumg.edu.gt.proyectotiendalafelicidad.db.DetalleCompra;
import miumg.edu.gt.proyectotiendalafelicidad.db.Producto;

public class ProductoC {

    private EntityManagerFactory emf;
    private ProductoJpaController productoController;
    private DetalleCompraJpaController detalleCompraController;

    public ProductoC() {
        emf = Persistence.createEntityManagerFactory("TiendaLaFelicidad");
        productoController = new ProductoJpaController(emf);
        detalleCompraController = new DetalleCompraJpaController(emf);
    }

    // Método para crear o actualizar un producto
    public void crearOActualizarProducto(String nombre, String descripcion, int cantidad, Categoria categoriaSeleccionada) throws Exception {
        try {
            Producto productoExistente = productoController.findProductoEntities().stream()
                    .filter(p -> p.getIdCategoria().equals(categoriaSeleccionada)
                            && p.getNombre() != null
                            && p.getNombre().equalsIgnoreCase(nombre))
                    .findFirst()
                    .orElse(null);

            if (productoExistente != null) {
                productoExistente.setStock(productoExistente.getStock() + cantidad);
                productoController.edit(productoExistente);
            } else {
                Producto nuevoProducto = new Producto();
                nuevoProducto.setNombre(nombre);
                nuevoProducto.setDescripcion(descripcion);
                nuevoProducto.setStock(cantidad);
                nuevoProducto.setIdCategoria(categoriaSeleccionada);
                productoController.create(nuevoProducto);
            }
        } catch (Exception e) {
            throw new Exception("Error al crear o actualizar producto: " + e.getMessage(), e);
        }
    }

    // Listar productos por nombre de categoría
    public List<Producto> listarProductosPorCategoria(String nombreCategoria) {
        return productoController.findProductoEntities().stream()
                .filter(p -> p.getIdCategoria().getNombreCategoria().equalsIgnoreCase(nombreCategoria))
                .collect(Collectors.toList());
    }

    // Eliminar producto y sus detalles de compra
    public void eliminarProductoConDetalles(int idProducto) throws Exception {
        Producto producto = productoController.findProducto(idProducto);
        if (producto != null) {
            // Forzar carga de listas para que CascadeType.ALL funcione
            producto.getDetalleCompraList().size();
            producto.getDetalleVentaList().size();

            // Eliminar detalles de compra
            List<DetalleCompra> detalles = detalleCompraController.findDetalleCompraEntities().stream()
                    .filter(d -> d.getIdProducto() != null && d.getIdProducto().getIdProducto().equals(idProducto))
                    .collect(Collectors.toList());

            for (DetalleCompra d : detalles) {
                detalleCompraController.destroy(d.getIdDetalleCompra());
            }

            // Finalmente eliminar el producto
            productoController.destroy(idProducto);
        }
    }

    // Cerrar EntityManagerFactory
    public void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}