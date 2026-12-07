package pe.edu.utp.inventario.dao;

import java.util.List;
import java.util.Optional;
import pe.edu.utp.inventario.modelo.Categoria;

public interface CategoriaDAO {
    List<Categoria> listar();

    Optional<Categoria> buscarPorId(int id);

    void insertar(Categoria c);

    boolean actualizar(Categoria c);

    boolean eliminar(int id);
}
