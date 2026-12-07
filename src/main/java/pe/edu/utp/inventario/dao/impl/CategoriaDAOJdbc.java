package pe.edu.utp.inventario.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pe.edu.utp.inventario.config.ConexionBD;
import pe.edu.utp.inventario.dao.CategoriaDAO;
import pe.edu.utp.inventario.dao.DAOException;
import pe.edu.utp.inventario.modelo.Categoria;

public class CategoriaDAOJdbc implements CategoriaDAO {
    private static final Logger log = LoggerFactory.getLogger(CategoriaDAOJdbc.class);

    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id_categoria"), rs.getString("nombre"), rs.getString("descripcion"));
    }

    @Override
    public List<Categoria> listar() {
        String sql = "SELECT id_categoria, nombre, descripcion FROM categoria ORDER BY nombre";
        List<Categoria> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                lista.add(mapear(rs));
            return lista;
        } catch (SQLException e) {
            log.error("Error listando categorias", e);
            throw new DAOException("Error al listar categorías", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        String sql = "SELECT id_categoria, nombre, descripcion FROM categoria WHERE id_categoria = ?";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar la categoría", e);
        }
    }

    @Override
    public void insertar(Categoria c) {
        String sql = "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.executeUpdate();
            log.info("Categoria creada: {}", c.getNombre());
        } catch (SQLException e) {
            log.error("Error insertando categoria", e);
            throw new DAOException("No se pudo guardar la categoría (¿nombre duplicado?)", e);
        }
    }

    @Override
    public boolean actualizar(Categoria c) {
        String sql = "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id_categoria = ?";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setInt(3, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error actualizando categoria", e);
            throw new DAOException("No se pudo actualizar la categoría", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM categoria WHERE id_categoria = ?";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.warn("No se pudo eliminar categoria {}: {}", id, e.getMessage());
            throw new DAOException("No se puede eliminar: la categoría tiene productos asociados", e);
        }
    }
}
