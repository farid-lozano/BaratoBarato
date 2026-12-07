package pe.edu.utp.inventario.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pe.edu.utp.inventario.config.ConexionBD;
import pe.edu.utp.inventario.dao.DAOException;
import pe.edu.utp.inventario.dao.UsuarioDAO;
import pe.edu.utp.inventario.modelo.Usuario;

public class UsuarioDAOJdbc implements UsuarioDAO {
    private static final Logger log = LoggerFactory.getLogger(UsuarioDAOJdbc.class);

    @Override
    public Optional<Usuario> buscarPorUsuario(String usuario) {
        String sql = "SELECT id_usuario, nombre_completo, usuario, password_hash, rol "
                + "FROM usuario WHERE usuario = ? AND activo = 1";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id_usuario"));
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setRol(rs.getString("rol"));
                    return Optional.of(u);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            log.error("Error buscando usuario", e);
            throw new DAOException("Error al consultar el usuario", e);
        }
    }
}
