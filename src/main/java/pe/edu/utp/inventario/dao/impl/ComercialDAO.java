package pe.edu.utp.inventario.dao.impl;

import java.sql.*;
import java.util.*;
import java.math.*;
import pe.edu.utp.inventario.config.ConexionBD;

public class ComercialDAO {
    public List<Map<String, Object>> consultar(String sql, Object... args) throws SQLException {
        try (Connection c = ConexionBD.obtener(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++)
                p.setObject(i + 1, args[i]);
            try (ResultSet r = p.executeQuery()) {
                var out = new ArrayList<Map<String, Object>>();
                while (r.next()) {
                    var m = new LinkedHashMap<String, Object>();
                    for (int i = 1; i <= r.getMetaData().getColumnCount(); i++)
                        m.put(r.getMetaData().getColumnLabel(i), r.getObject(i));
                    out.add(m);
                }
                return out;
            }
        }
    }

    public void usuario(String nombre, String login, String hash, String rol) throws SQLException {
        try (Connection c = ConexionBD.obtener();
                PreparedStatement p = c.prepareStatement(
                        "INSERT INTO usuario(nombre_completo,usuario,password_hash,rol) VALUES(?,?,?,?)")) {
            p.setString(1, nombre);
            p.setString(2, login);
            p.setString(3, hash);
            p.setString(4, rol);
            p.executeUpdate();
        }
    }

    public int vender(int usuario, String cliente, Map<Integer, Integer> items, String pago) throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO venta(id_usuario,cliente,pago,caja_id) VALUES(?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1, usuario);
                    p.setString(2, cliente);
                    p.setString(3, pago);
                    p.setInt(4, cajaAbierta(c, usuario));
                    p.executeUpdate();
                    try (ResultSet r = p.getGeneratedKeys()) {
                        r.next();
                        id = r.getInt(1);
                    }
                }
                BigDecimal total = BigDecimal.ZERO;
                for (var e : new TreeMap<>(items).entrySet()) {
                    int prod = e.getKey(), cant = e.getValue();
                    if (cant <= 0)
                        throw new IllegalArgumentException("Cantidad inválida");
                    String nombre;
                    BigDecimal precio, costo;
                    try (PreparedStatement p = c.prepareStatement(
                            "SELECT nombre,precio_venta,precio_compra,stock FROM producto WHERE activo=1 AND id_producto=? FOR UPDATE")) {
                        p.setInt(1, prod);
                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next() || r.getInt(4) < cant)
                                throw new IllegalArgumentException("Stock insuficiente");
                            nombre = r.getString(1);
                            precio = r.getBigDecimal(2);
                            costo = r.getBigDecimal(3);
                        }
                    }
                    try (PreparedStatement p = c.prepareStatement(
                            "INSERT INTO venta_detalle(venta_id,producto_id,nombre,cantidad,precio,costo) VALUES(?,?,?,?,?,?)")) {
                        p.setInt(1, id);
                        p.setInt(2, prod);
                        p.setString(3, nombre);
                        p.setInt(4, cant);
                        p.setBigDecimal(5, precio);
                        p.setBigDecimal(6, costo);
                        p.executeUpdate();
                    }
                    try (PreparedStatement p = c
                            .prepareStatement("UPDATE producto SET stock=stock-? WHERE id_producto=?")) {
                        p.setInt(1, cant);
                        p.setInt(2, prod);
                        p.executeUpdate();
                    }
                    try (PreparedStatement p = c.prepareStatement(
                            "INSERT INTO movimiento_stock(id_producto,id_usuario,tipo,cantidad,motivo) VALUES(?,?,'SALIDA',?,?)")) {
                        p.setInt(1, prod);
                        p.setInt(2, usuario);
                        p.setInt(3, cant);
                        p.setString(4, "Venta #" + id);
                        p.executeUpdate();
                    }
                    total = total.add(precio.multiply(BigDecimal.valueOf(cant)));
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE venta SET total=? WHERE id=?")) {
                    p.setBigDecimal(1, total);
                    p.setInt(2, id);
                    p.executeUpdate();
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public static int cajaAbierta(Connection c, int usuario) throws SQLException {
        try (var p = c.prepareStatement("SELECT id FROM caja WHERE usuario_id=? AND cierre IS NULL FOR UPDATE")) {
            p.setInt(1, usuario);
            try (var r = p.executeQuery()) {
                if (!r.next())
                    throw new IllegalArgumentException("Abra una caja antes de vender");
                return r.getInt(1);
            }
        }
    }

    public void ejecutar(String sql, Object... args) throws SQLException {
        try (var c = ConexionBD.obtener()) {
            exec(c, sql, args);
        }
    }

    public static void exec(Connection c, String sql, Object... args) throws SQLException {
        try (var p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++)
                p.setObject(i + 1, args[i]);
            p.executeUpdate();
        }
    }

    public void caja(int usuario, boolean abrir, BigDecimal monto) throws SQLException {
        if (monto.signum() < 0)
            throw new IllegalArgumentException("Monto inválido");
        try (var c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                try (var p = c.prepareStatement("SELECT id_usuario FROM usuario WHERE id_usuario=? FOR UPDATE")) {
                    p.setInt(1, usuario);
                    try (var r = p.executeQuery()) {
                        r.next();
                    }
                }
                if (abrir) {
                    try (var p = c.prepareStatement("SELECT id FROM caja WHERE usuario_id=? AND cierre IS NULL")) {
                        p.setInt(1, usuario);
                        try (var r = p.executeQuery()) {
                            if (r.next())
                                throw new IllegalArgumentException("Ya existe caja abierta");
                        }
                    }
                    exec(c, "INSERT INTO caja(usuario_id,inicial) VALUES(?,?)", usuario, monto);
                } else {
                    int id = cajaAbierta(c, usuario);
                    exec(c, "UPDATE caja SET cierre=NOW(),contado=?,esperado=inicial+(SELECT COALESCE(SUM(total),0) FROM venta WHERE caja_id=? AND estado='EMITIDA' AND pago='EFECTIVO') WHERE id=?",
                            monto, id, id);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void anular(int id, int usuario) throws SQLException {
        try (var c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                try (var p = c.prepareStatement("SELECT estado,caja_id FROM venta WHERE id=? FOR UPDATE")) {
                    p.setInt(1, id);
                    try (var r = p.executeQuery()) {
                        if (!r.next() || !"EMITIDA".equals(r.getString(1)))
                            throw new IllegalArgumentException("Venta no disponible");
                        int caja = r.getInt(2);
                        if (caja > 0) {
                            try (var q = c.prepareStatement("SELECT cierre FROM caja WHERE id=? FOR UPDATE")) {
                                q.setInt(1, caja);
                                try (var z = q.executeQuery()) {
                                    if (z.next() && z.getObject(1) != null)
                                        throw new IllegalArgumentException("Caja cerrada; no se puede anular");
                                }
                            }
                        }
                    }
                }
                try (var p = c.prepareStatement(
                        "SELECT producto_id,cantidad FROM venta_detalle WHERE venta_id=? ORDER BY producto_id")) {
                    p.setInt(1, id);
                    try (var r = p.executeQuery()) {
                        while (r.next()) {
                            int prod = r.getInt(1), cant = r.getInt(2);
                            exec(c, "UPDATE producto SET stock=stock+? WHERE id_producto=?", cant, prod);
                            exec(c, "INSERT INTO movimiento_stock(id_producto,id_usuario,tipo,cantidad,motivo) VALUES(?,?,'ENTRADA',?,?)",
                                    prod, usuario, cant, "Anulación venta #" + id);
                        }
                    }
                }
                exec(c, "UPDATE venta SET estado='ANULADA' WHERE id=?", id);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void comprar(int usuario, int proveedor, int producto, int cantidad, BigDecimal costo) throws SQLException {
        if (cantidad <= 0 || costo.signum() < 0)
            throw new IllegalArgumentException("Cantidad o costo inválido");
        try (var c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (var p = c.prepareStatement("INSERT INTO compra(proveedor_id,usuario_id,total) VALUES(?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1, proveedor);
                    p.setInt(2, usuario);
                    p.setBigDecimal(3, costo.multiply(BigDecimal.valueOf(cantidad)));
                    p.executeUpdate();
                    try (var r = p.getGeneratedKeys()) {
                        r.next();
                        id = r.getInt(1);
                    }
                }
                exec(c, "INSERT INTO compra_detalle(compra_id,producto_id,cantidad,costo) VALUES(?,?,?,?)", id,
                        producto, cantidad, costo);
                exec(c, "UPDATE producto SET precio_compra=ROUND((stock*precio_compra+?*?)/(stock+?),2),stock=stock+? WHERE id_producto=?",
                        cantidad, costo, cantidad, cantidad, producto);
                exec(c, "INSERT INTO movimiento_stock(id_producto,id_usuario,tipo,cantidad,motivo) VALUES(?,?,'ENTRADA',?,?)",
                        producto, usuario, cantidad, "Compra #" + id);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
