package pe.edu.utp.inventario.dao;

import java.util.List;
import java.util.Optional;
import pe.edu.utp.inventario.modelo.Producto;

public interface ProductoDAO {
    /**
     * Lista productos activos aplicando filtros opcionales (null/false = sin
     * filtro).
     */
    List<Producto> listar(String texto, Integer idCategoria, boolean soloBajoStock);

    Optional<Producto> buscarPorId(int id);

    boolean existeCodigo(String codigo, int excluirId);

    void insertar(Producto p);

    boolean actualizar(Producto p);

    /** Baja logica (activo = 0) para conservar el historial de movimientos. */
    boolean eliminar(int id);
}
