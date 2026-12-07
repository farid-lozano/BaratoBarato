package pe.edu.utp.inventario.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pe.edu.utp.inventario.config.ConexionBD;
import pe.edu.utp.inventario.dao.DAOException;
import pe.edu.utp.inventario.dao.MovimientoDAO;
import pe.edu.utp.inventario.modelo.MovimientoStock;
import pe.edu.utp.inventario.servicio.StockInsuficienteException;

public class MovimientoDAOJdbc implements MovimientoDAO {
    private static final Logger log = LoggerFactory.getLogger(MovimientoDAOJdbc.class);

    @Override
    public void registrar(MovimientoStock m) throws StockInsuficienteException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                // Bloqueo de fila para evitar condiciones de carrera entre dos usuarios
                int stockActual;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT stock FROM producto WHERE id_producto = ? AND activo = 1 FOR UPDATE")) {
                    ps.setInt(1, m.getIdProducto());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next())
                            throw new DAOException("El producto no existe", null);
                        stockActual = rs.getInt(1);
                    }
                }
                int delta = (m.getTipo() == MovimientoStock.Tipo.ENTRADA) ? m.getCantidad() : -m.getCantidad();
                if (stockActual + delta < 0) {
                    cn.rollback();
                    throw new StockInsuficienteException(
                            "Stock insuficiente: disponible " + stockActual + ", solicitado " + m.getCantidad());
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE producto SET stock = stock + ? WHERE id_producto = ?")) {
                    ps.setInt(1, delta);
                    ps.setInt(2, m.getIdProducto());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO movimiento_stock (id_producto, id_usuario, tipo, cantidad, motivo) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, m.getIdProducto());
                    ps.setInt(2, m.getIdUsuario());
                    ps.setString(3, m.getTipo().name());
                    ps.setInt(4, m.getCantidad());
                    ps.setString(5, m.getMotivo());
                    ps.executeUpdate();
                }
                cn.commit();
                log.info("Movimiento {} de {} unidades (producto {})", m.getTipo(), m.getCantidad(), m.getIdProducto());
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            log.error("Error registrando movimiento", e);
            throw new DAOException("No se pudo registrar el movimiento", e);
        }
    }

    @Override
    public List<MovimientoStock> ultimos(int limite) {
        String sql = "SELECT m.id_movimiento, m.id_producto, p.nombre AS producto, m.id_usuario, "
                + "u.usuario, m.tipo, m.cantidad, m.motivo, m.fecha "
                + "FROM movimiento_stock m "
                + "JOIN producto p ON p.id_producto = m.id_producto "
                + "JOIN usuario u ON u.id_usuario = m.id_usuario "
                + "ORDER BY m.fecha DESC, m.id_movimiento DESC LIMIT ?";
        List<MovimientoStock> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoStock m = new MovimientoStock();
                    m.setId(rs.getInt("id_movimiento"));
                    m.setIdProducto(rs.getInt("id_producto"));
                    m.setProducto(rs.getString("producto"));
                    m.setIdUsuario(rs.getInt("id_usuario"));
                    m.setUsuario(rs.getString("usuario"));
                    m.setTipo(MovimientoStock.Tipo.valueOf(rs.getString("tipo")));
                    m.setCantidad(rs.getInt("cantidad"));
                    m.setMotivo(rs.getString("motivo"));
                    Timestamp ts = rs.getTimestamp("fecha");
                    m.setFecha(ts == null ? null : ts.toLocalDateTime());
                    lista.add(m);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Error al listar movimientos", e);
        }
    }
}
