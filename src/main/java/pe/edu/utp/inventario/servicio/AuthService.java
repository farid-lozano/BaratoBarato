package pe.edu.utp.inventario.servicio;

import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pe.edu.utp.inventario.dao.UsuarioDAO;
import pe.edu.utp.inventario.modelo.Usuario;

/** Autenticacion: compara la contrasena contra el hash BCrypt almacenado. */
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UsuarioDAO usuarioDAO;

    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Optional<Usuario> autenticar(String usuario, String password) {
        if (usuario == null || usuario.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        Optional<Usuario> u = usuarioDAO.buscarPorUsuario(usuario.trim());
        if (u.isPresent() && BCrypt.checkpw(password, u.get().getPasswordHash())) {
            log.info("Inicio de sesion correcto: {}", usuario);
            return u;
        }
        log.warn("Intento de acceso fallido para el usuario '{}'", usuario);
        return Optional.empty();
    }
}
