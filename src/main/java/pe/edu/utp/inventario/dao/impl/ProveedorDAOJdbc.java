package pe.edu.utp.inventario.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import pe.edu.utp.inventario.config.ConexionBD;
import pe.edu.utp.inventario.dao.DAOException;
import pe.edu.utp.inventario.dao.ProveedorDAO;
import pe.edu.utp.inventario.modelo.Proveedor;

public class ProveedorDAOJdbc implements ProveedorDAO {
    @Override
    public List<Proveedor> listar() {
        String sql = "SELECT id_proveedor, razon_social, ruc, telefono, correo "
                + "FROM proveedor WHERE activo = 1 ORDER BY razon_social";
        List<Proveedor> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor p = new Proveedor();
                p.setId(rs.getInt("id_proveedor"));
                p.setRazonSocial(rs.getString("razon_social"));
                p.setRuc(rs.getString("ruc"));
                p.setTelefono(rs.getString("telefono"));
                p.setCorreo(rs.getString("correo"));
                lista.add(p);
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Error al listar proveedores", e);
        }
    }

    public void guardar(Proveedor p) {
        String sql = p.getId() == 0 ? "INSERT INTO proveedor(razon_social,ruc,telefono,correo) VALUES(?,?,?,?)"
                : "UPDATE proveedor SET razon_social=?,ruc=?,telefono=?,correo=? WHERE id_proveedor=? AND activo=1";
        try (Connection c = ConexionBD.obtener(); PreparedStatement q = c.prepareStatement(sql)) {
            q.setString(1, p.getRazonSocial());
            q.setString(2, p.getRuc());
            q.setString(3, p.getTelefono());
            q.setString(4, p.getCorreo());
            if (p.getId() != 0)
                q.setInt(5, p.getId());
            if (q.executeUpdate() != 1)
                throw new IllegalArgumentException("Proveedor no disponible");
        } catch (SQLException e) {
            throw new DAOException("Error al guardar proveedor", e);
        }
    }

    public void desactivar(int id) {
        try (Connection c = ConexionBD.obtener();
                PreparedStatement q = c
                        .prepareStatement("UPDATE proveedor SET activo=0 WHERE id_proveedor=? AND activo=1")) {
            q.setInt(1, id);
            if (q.executeUpdate() != 1)
                throw new IllegalArgumentException("Proveedor no disponible");
        } catch (SQLException e) {
            throw new DAOException("Error al desactivar proveedor", e);
        }
    }
}
