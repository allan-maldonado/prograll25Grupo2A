package miumg.edu.gt.proyectotiendalafelicidad.igu.Formulario.Class;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import miumg.edu.gt.proyectotiendalafelicidad.CategoriaJpaController;
import miumg.edu.gt.proyectotiendalafelicidad.db.Categoria;

/**
 * Clase para crear y manejar categorías usando JPA
 * @author Jose
 */
public class CategoriaC {

    private EntityManagerFactory emf;
    private CategoriaJpaController categoriaController;

    public CategoriaC() {
        emf = Persistence.createEntityManagerFactory("TiendaLaFelicidad"); 
        categoriaController = new CategoriaJpaController(emf);
    }

    /** Crear una nueva categoría */
    public Categoria crearCategoria(String nombreCategoria) throws Exception {
        if (nombreCategoria == null || nombreCategoria.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
        }

        Categoria nuevaCategoria = new Categoria();
        nuevaCategoria.setNombreCategoria(nombreCategoria);
        categoriaController.create(nuevaCategoria); // persiste en la BD
        return nuevaCategoria; // devuelve la categoría recién creada
    }

    /** Buscar categoría por nombre */
    public Categoria buscarCategoriaPorNombre(String nombreCategoria) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Categoria c WHERE c.nombreCategoria = :nombre", Categoria.class)
                     .setParameter("nombre", nombreCategoria)
                     .getSingleResult();
        } catch (Exception e) {
            return null; // si no encuentra ninguna categoría
        } finally {
            em.close();
        }
    }

    /** Listar todas las categorías (para llenar ComboBox) */
    public List<Categoria> listarCategorias() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Categoria c", Categoria.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}