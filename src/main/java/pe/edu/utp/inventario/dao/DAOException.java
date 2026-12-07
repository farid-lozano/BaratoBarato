package pe.edu.utp.inventario.dao;

/**
 * Excepcion no verificada que envuelve errores de persistencia (SQLException).
 */
public class DAOException extends RuntimeException {
    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
