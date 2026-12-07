package pe.edu.utp.inventario.dao;

import java.util.Optional;
import pe.edu.utp.inventario.modelo.Usuario;

public interface UsuarioDAO {
    Optional<Usuario> buscarPorUsuario(String usuario);
}
