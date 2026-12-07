package pe.edu.utp.inventario.academico;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@ApplicationScoped
public class CatalogoJpa {

    private EntityManagerFactory emf;

    private synchronized EntityManagerFactory obtenerFactory() {

        if (emf != null && emf.isOpen()) {
            return emf;
        }

        Properties config = new Properties();

        try (InputStream archivo = getClass()
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (archivo == null) {
                throw new IllegalStateException(
                        "No se encontro db.properties");
            }

            config.load(archivo);

            Map<String, Object> propiedades = new HashMap<>();

            propiedades.put(
                    "jakarta.persistence.jdbc.url",
                    obtenerConfiguracion(config, "DB_URL", "db.url"));

            propiedades.put(
                    "jakarta.persistence.jdbc.user",
                    obtenerConfiguracion(config, "DB_USER", "db.user"));

            propiedades.put(
                    "jakarta.persistence.jdbc.password",
                    obtenerConfiguracion(
                            config, "DB_PASSWORD", "db.password"));

            emf = Persistence.createEntityManagerFactory(
                    "BaratoBaratoPU",
                    propiedades);

            return emf;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Error al inicializar la persistencia JPA", e);
        }
    }

    private String obtenerConfiguracion(
            Properties config,
            String variable,
            String propiedad) {

        String valor = System.getenv(variable);

        if (valor != null && !valor.isBlank()) {
            return valor;
        }

        return config.getProperty(propiedad);
    }

    public List<CatalogoEntidad> listar() {

        EntityManager em = obtenerFactory()
                .createEntityManager();

        try {

            return em.createQuery(
                    "SELECT p FROM CatalogoEntidad p " +
                            "WHERE p.activo = true ORDER BY p.nombre",
                    CatalogoEntidad.class).getResultList();

        } finally {
            em.close();
        }
    }

    public List<CatalogoEntidad> buscar(String texto) {

        if (texto == null || texto.isBlank()) {
            return listar();
        }

        EntityManager em = obtenerFactory()
                .createEntityManager();

        try {

            return em.createQuery(
                    "SELECT p FROM CatalogoEntidad p " +
                            "WHERE p.activo = true AND " +
                            "(LOWER(p.nombre) LIKE :texto OR " +
                            "LOWER(p.codigo) LIKE :texto) " +
                            "ORDER BY p.nombre",
                    CatalogoEntidad.class)
                    .setParameter(
                            "texto",
                            "%" + texto.trim().toLowerCase(
                                    java.util.Locale.ROOT) + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public CatalogoEntidad buscarPorId(int id) {

        EntityManager em = obtenerFactory()
                .createEntityManager();

        try {

            CatalogoEntidad producto = em.find(CatalogoEntidad.class, id);

            return producto != null && producto.isActivo()
                    ? producto
                    : null;

        } finally {
            em.close();
        }
    }

    @PreDestroy
    public synchronized void cerrar() {

        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}