package pe.edu.utp.inventario.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pe.edu.utp.inventario.config.ConexionBD;
import pe.edu.utp.inventario.dao.DAOException;
import pe.edu.utp.inventario.dao.ProductoDAO;
import pe.edu.utp.inventario.modelo.Producto;

public class ProductoDAOJdbc implements ProductoDAO {
    private static final Logger log = LoggerFactory.getLogger(ProductoDAOJdbc.class);

    private static final String SELECT_BASE = "SELECT p.id_producto, p.codigo, p.nombre, p.descripcion, p.id_categoria, c.nombre AS categoria, "
            + "p.id_proveedor, pr.razon_social AS proveedor, p.precio_compra, p.precio_venta, p.stock, p.stock_minimo "
            + "FROM producto p "
            + "JOIN categoria c ON c.id_categoria = p.id_categoria "
            + "LEFT JOIN proveedor pr ON pr.id_proveedor = p.id_proveedor "
            + "WHERE p.activo = 1 ";

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setCategoria(rs.getString("categoria"));
        int idProv = rs.getInt("id_proveedor");
        p.setIdProveedor(rs.wasNull() ? null : idProv);
        p.setProveedor(rs.getString("proveedor"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setStock(rs.getInt("stock"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        return p;
    }

    @Override
    public List<Producto> listar(String texto, Integer idCategoria, boolean soloBajoStock) {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (p.nombre LIKE ? OR p.codigo LIKE ?) ");
            String like = "%" + texto.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (idCategoria != null) {
            sql.append("AND p.id_categoria = ? ");
            params.add(idCategoria);
        }
        if (soloBajoStock) {
            sql.append("AND p.stock <= p.stock_minimo ");
        }
        sql.append("ORDER BY p.nombre");

        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            log.error("Error listando productos", e);
            throw new DAOException("Error al listar productos", e);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int id) {
        String sql = SELECT_BASE + "AND p.id_producto = ?";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar el producto", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo, int excluirId) {
        String sql = "SELECT COUNT(*) FROM producto WHERE codigo = ? AND id_producto <> ?";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al validar el código", e);
        }
    }

    @Override
    public void insertar(Producto p) {
        String sql = "INSERT INTO producto (codigo, nombre, descripcion, id_categoria, id_proveedor, "
                + "precio_compra, precio_venta, stock, stock_minimo) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, p);
            ps.setInt(8, p.getStock());
            ps.setInt(9, p.getStockMinimo());
            ps.executeUpdate();
            log.info("Producto creado: {}", p.getCodigo());
        } catch (SQLException e) {
            log.error("Error insertando producto", e);
            throw new DAOException("No se pudo guardar el producto", e);
        }
    }

    @Override
    public boolean actualizar(Producto p) {
        // El stock NO se modifica aqui: solo cambia mediante movimientos
        // (entradas/salidas).
        String sql = "UPDATE producto SET codigo=?, nombre=?, descripcion=?, id_categoria=?, id_proveedor=?, "
                + "precio_compra=?, precio_venta=?, stock_minimo=? WHERE id_producto=? AND activo=1";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, p);
            ps.setInt(8, p.getStockMinimo());
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error actualizando producto", e);
            throw new DAOException("No se pudo actualizar el producto", e);
        }
    }

    private void asignar(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getNombre());
        ps.setString(3, p.getDescripcion());
        ps.setInt(4, p.getIdCategoria());
        if (p.getIdProveedor() == null)
            ps.setNull(5, Types.INTEGER);
        else
            ps.setInt(5, p.getIdProveedor());
        ps.setBigDecimal(6, p.getPrecioCompra());
        ps.setBigDecimal(7, p.getPrecioVenta());
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "UPDATE producto SET activo = 0 WHERE id_producto = ?";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok)
                log.info("Producto dado de baja: id={}", id);
            return ok;
        } catch (SQLException e) {
            throw new DAOException("No se pudo eliminar el producto", e);
        }
    }
}
