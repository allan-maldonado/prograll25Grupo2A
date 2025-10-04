package miumg.edu.gt.proyectotiendalafelicidad.igu.Formulario.Class;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import miumg.edu.gt.proyectotiendalafelicidad.CategoriaJpaController;
import miumg.edu.gt.proyectotiendalafelicidad.db.Categoria;
import miumg.edu.gt.proyectotiendalafelicidad.db.Producto;
import java.util.List;

public class Compra {

    // Clase interna estática
    public static class CompraProducto {

        // Reusar el EntityManagerFactory en toda la app
        private static final EntityManagerFactory emf
                = Persistence.createEntityManagerFactory("TiendaLaFelicidad");

        private final CategoriaJpaController categoriaController;

        public CompraProducto() {
            categoriaController = new CategoriaJpaController(emf);
        }

        // Listar todas las categorías
        public List<Categoria> obtenerCategorias() {
            return categoriaController.findCategoriaEntities();
        }

        // Crear nueva categoría
        public void crearNuevaCategoria(String nombre) {
            Categoria c = new Categoria();
            c.setNombreCategoria(nombre);
            categoriaController.create(c);
        }

        // Obtener o crear categoría (si no existe)
        public Categoria obtenerOCrearCategoria(EntityManager em, String nombreCategoria) {
            try {
                return em.createQuery(
                        "SELECT c FROM Categoria c WHERE c.nombreCategoria = :nombre",
                        Categoria.class)
                        .setParameter("nombre", nombreCategoria)
                        .getSingleResult();
            } catch (NoResultException ex) {
                Categoria categoria = new Categoria();
                categoria.setNombreCategoria(nombreCategoria);
                em.persist(categoria);
                return categoria;
            }
        }

        // Obtener o crear producto (si no existe) y actualizar stock
        public Producto obtenerOCrearProducto(EntityManager em, String detalleTexto, String nombreCategoria,
                int cantidad, Categoria categoria) {
            // Si el detalle está vacío, le asignamos un nombre genérico
            String nombreProductoFinal = (detalleTexto == null || detalleTexto.isEmpty())
                    ? "Producto de " + nombreCategoria
                    : detalleTexto;
            try {
                // Intentamos obtener el producto existente
                Producto producto = em.createQuery(
                        "SELECT p FROM Producto p WHERE p.nombre = :nombre AND p.idCategoria = :cat",
                        Producto.class)
                        .setParameter("nombre", nombreProductoFinal)
                        .setParameter("cat", categoria)
                        .getSingleResult();

                // Actualizamos el stock evitando null
                Integer stockActual = producto.getStock();
                producto.setStock((stockActual == null ? 0 : stockActual) + cantidad);

                // Actualizamos la descripción
                producto.setDescripcion(detalleTexto);

                // Guardamos cambios
                em.merge(producto);
                return producto;

            } catch (NoResultException e) {
                // Si no existe, creamos uno nuevo
                Producto producto = new Producto();
                producto.setNombre(nombreProductoFinal);
                producto.setDescripcion(detalleTexto);
                producto.setStock(cantidad);
                producto.setIdCategoria(categoria);
                em.persist(producto);
                return producto;
            }
        }

        // Obtener un EntityManager para usarlo en operaciones
        public EntityManager getEntityManager() {
            return emf.createEntityManager();
        }
    }
}
