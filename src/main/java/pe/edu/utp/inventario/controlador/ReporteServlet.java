package pe.edu.utp.inventario.controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import pe.edu.utp.inventario.config.ConexionBD;

@WebServlet("/app/reportes")
public class ReporteServlet extends HttpServlet {
    protected void doGet(HttpServletRequest r, HttpServletResponse s) throws IOException, ServletException {
        String tipo = Objects.toString(r.getParameter("tipo"), "inventario");
        if (tipo.equals("ventas")
                && !((pe.edu.utp.inventario.modelo.Usuario) r.getSession().getAttribute("usuario")).isAdmin()) {
            s.sendError(403);
            return;
        }
        String base = "SELECT codigo,nombre,stock,stock_minimo,precio_compra,stock*precio_compra AS valor FROM producto WHERE activo=1";
        String sql;
        String titulo;
        List<String> cab;
        List<String> campos;
        int sumar = -1;
        boolean moneda = false;
        String desde = Objects.toString(r.getParameter("desde"), ""),
                hasta = Objects.toString(r.getParameter("hasta"), "");
        java.time.LocalDate d, h;
        try {
            d = desde.isBlank() ? LocalDate.of(2000, 1, 1) : LocalDate.parse(desde);
            h = hasta.isBlank() ? LocalDate.now(ZoneId.of("America/Lima")) : LocalDate.parse(hasta);
            if (h.isBefore(d))
                throw new IllegalArgumentException();
        } catch (RuntimeException e) {
            s.sendError(400, "Fechas inválidas");
            return;
        }
        boolean fechas = false;
        int movimiento = 0;
        switch (tipo) {
            case "ventas":
                titulo = "Ventas a clientes";
                sql = "SELECT v.id,v.fecha,v.cliente,u.usuario,v.total FROM venta v JOIN usuario u ON u.id_usuario=v.id_usuario WHERE v.estado='EMITIDA' AND v.fecha>=? AND v.fecha<? ORDER BY v.fecha DESC";
                cab = List.of("N°", "Fecha", "Cliente", "Vendedor", "Total S/");
                campos = List.of("id", "fecha", "cliente", "usuario", "total");
                sumar = 4;
                moneda = true;
                fechas = true;
                break;
            case "compras":
                titulo = "Compras a proveedores";
                sql = "SELECT c.id,c.fecha,p.razon_social,c.total FROM compra c JOIN proveedor p ON p.id_proveedor=c.proveedor_id WHERE c.fecha>=? AND c.fecha<? ORDER BY c.fecha DESC";
                cab = List.of("N°", "Fecha", "Proveedor", "Total S/");
                campos = List.of("id", "fecha", "razon_social", "total");
                sumar = 3;
                moneda = true;
                fechas = true;
                break;
            case "movimiento":
                titulo = "Constancia de movimiento";
                movimiento = Params.entero(r, "id", 0);
                sql = "SELECT m.id_movimiento,m.fecha,p.nombre,m.tipo,m.cantidad,u.usuario,m.motivo FROM movimiento_stock m JOIN producto p ON p.id_producto=m.id_producto JOIN usuario u ON u.id_usuario=m.id_usuario WHERE m.id_movimiento=?";
                cab = List.of("N°", "Fecha", "Producto", "Tipo", "Cantidad", "Usuario", "Motivo");
                campos = List.of("id_movimiento", "fecha", "nombre", "tipo", "cantidad", "usuario", "motivo");
                break;
            case "inventario":
            case "valorizacion":
                titulo = tipo.equals("inventario") ? "Inventario general" : "Valorización al costo";
                sql = base + " ORDER BY nombre";
                cab = List.of("Código", "Producto", "Stock", "Costo unit. S/", "Importe S/");
                campos = List.of("codigo", "nombre", "stock", "precio_compra", "valor");
                sumar = 4;
                moneda = true;
                break;
            case "reposicion":
                titulo = "Productos por reponer";
                sql = "SELECT codigo,nombre,stock,stock_minimo,GREATEST(stock_minimo-stock,0) AS faltante FROM producto WHERE activo=1 AND stock<=stock_minimo ORDER BY stock,nombre";
                cab = List.of("Código", "Producto", "Stock", "Mínimo", "Faltante");
                campos = List.of("codigo", "nombre", "stock", "stock_minimo", "faltante");
                sumar = 4;
                break;
            case "salidas30":
                titulo = "Salidas de los últimos 30 días";
                sql = "SELECT p.codigo,p.nombre,COALESCE(SUM(m.cantidad),0) AS cantidad FROM producto p JOIN movimiento_stock m ON m.id_producto=p.id_producto WHERE m.tipo='SALIDA' AND m.fecha>=NOW()-INTERVAL 30 DAY GROUP BY p.id_producto,p.codigo,p.nombre ORDER BY cantidad DESC";
                cab = List.of("Código", "Producto", "Unidades");
                campos = List.of("codigo", "nombre", "cantidad");
                sumar = 2;
                break;
            case "entradas":
            case "salidas":
            case "movimientos":
                titulo = tipo.equals("entradas") ? "Entradas de mercadería"
                        : tipo.equals("salidas") ? "Salidas de mercadería" : "Historial de movimientos";
                sql = "SELECT m.id_movimiento,DATE_FORMAT(m.fecha,'%d/%m/%Y %H:%i') AS fecha,p.nombre,m.tipo,m.cantidad,u.usuario,m.motivo FROM movimiento_stock m JOIN producto p ON p.id_producto=m.id_producto JOIN usuario u ON u.id_usuario=m.id_usuario"
                        + (tipo.equals("entradas") ? " WHERE m.tipo='ENTRADA'"
                                : tipo.equals("salidas") ? " WHERE m.tipo='SALIDA'" : "")
                        + (tipo.equals("movimientos") ? " WHERE " : " AND ")
                        + "m.fecha>=? AND m.fecha<? ORDER BY m.fecha DESC,m.id_movimiento DESC";
                fechas = true;
                cab = List.of("N°", "Fecha", "Producto", "Tipo", "Cantidad", "Usuario", "Motivo");
                campos = List.of("id_movimiento", "fecha", "nombre", "tipo", "cantidad", "usuario", "motivo");
                if (!tipo.equals("movimientos"))
                    sumar = 4;
                break;
            default:
                s.sendError(400, "Tipo de reporte inválido");
                return;
        }
        List<List<String>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        try (Connection c = ConexionBD.obtener(); PreparedStatement q = c.prepareStatement(sql)) {
            if (fechas) {
                q.setObject(1, d.atStartOfDay());
                q.setObject(2, h.plusDays(1).atStartOfDay());
            } else if (tipo.equals("movimiento")) {
                q.setInt(1, movimiento);
            }
            try (ResultSet rs = q.executeQuery()) {
                while (rs.next()) {
                    List<String> fila = new ArrayList<>();
                    for (String k : campos)
                        fila.add(Objects.toString(rs.getObject(k), "—"));
                    filas.add(fila);
                    if (sumar >= 0)
                        total = total.add(rs.getBigDecimal(campos.get(sumar)));
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error al generar reporte", e);
        }
        r.setAttribute("desde", desde);
        r.setAttribute("hasta", hasta);
        r.setAttribute("tipo", tipo);
        r.setAttribute("tituloReporte", titulo);
        r.setAttribute("cabeceras", cab);
        r.setAttribute("filas", filas);
        r.setAttribute("total", total);
        r.setAttribute("mostrarTotal", sumar >= 0);
        r.setAttribute("unidad", moneda ? "S/ " : "");
        r.setAttribute("fechaEmision",
                ZonedDateTime.now(ZoneId.of("America/Lima")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        r.getRequestDispatcher("/WEB-INF/vistas/reportes.jsp").forward(r, s);
    }
}
