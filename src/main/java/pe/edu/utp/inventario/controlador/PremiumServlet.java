package pe.edu.utp.inventario.controlador;

import java.io.*;
import java.math.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import pe.edu.utp.inventario.dao.impl.ComercialDAO;
import pe.edu.utp.inventario.modelo.Usuario;

@WebServlet({ "/app/compras", "/app/caja", "/app/anular" })
public class PremiumServlet extends HttpServlet {
    private final ComercialDAO dao = new ComercialDAO();

    protected void doGet(HttpServletRequest r, HttpServletResponse s) throws IOException, ServletException {
        String vista = r.getServletPath().substring(5);
        Usuario u = (Usuario) r.getSession().getAttribute("usuario");
        try {
            if (vista.equals("compras")) {
                r.setAttribute("proveedores",
                        dao.consultar("SELECT id_proveedor,razon_social FROM proveedor WHERE activo=1"));
                r.setAttribute("productos", dao.consultar("SELECT id_producto,nombre FROM producto WHERE activo=1"));
                r.setAttribute("filas", dao.consultar(
                        "SELECT c.id,c.fecha,p.razon_social,c.total,d.cantidad,d.costo,pr.nombre FROM compra c JOIN proveedor p ON p.id_proveedor=c.proveedor_id JOIN compra_detalle d ON d.compra_id=c.id JOIN producto pr ON pr.id_producto=d.producto_id ORDER BY c.id DESC"));
            } else if (vista.equals("caja")) {
                r.setAttribute("filas",
                        dao.consultar("SELECT * FROM caja WHERE usuario_id=? ORDER BY id DESC", u.getId()));
                r.setAttribute("resumen", dao.consultar(
                        "SELECT COALESCE(SUM(total),0) total, COALESCE(SUM(CASE WHEN pago='EFECTIVO' THEN total ELSE 0 END),0) efectivo, COALESCE(SUM(CASE WHEN pago='YAPE' THEN total ELSE 0 END),0) yape, COALESCE(SUM(CASE WHEN pago='PLIN' THEN total ELSE 0 END),0) plin, COALESCE(SUM(CASE WHEN pago='TARJETA' THEN total ELSE 0 END),0) tarjeta FROM venta WHERE estado='EMITIDA' AND fecha>=? AND fecha<? AND (?=1 OR id_usuario=?)",
                        java.time.LocalDate.now(java.time.ZoneId.of("America/Lima")),
                        java.time.LocalDate.now(java.time.ZoneId.of("America/Lima")).plusDays(1), u.isAdmin() ? 1 : 0,
                        u.getId()).get(0));
                var abiertas = dao.consultar(
                        "SELECT c.*, c.inicial+COALESCE((SELECT SUM(v.total) FROM venta v WHERE v.caja_id=c.id AND v.estado='EMITIDA' AND v.pago='EFECTIVO'),0) efectivo_actual FROM caja c WHERE c.usuario_id=? AND c.cierre IS NULL",
                        u.getId());
                if (!abiertas.isEmpty())
                    r.setAttribute("abierta", abiertas.get(0));
            } else {
                s.sendError(405);
                return;
            }
            r.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(r, s);
        } catch (java.sql.SQLException e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest r, HttpServletResponse s) throws IOException {
        String path = r.getServletPath();
        Usuario u = (Usuario) r.getSession().getAttribute("usuario");
        try {
            switch (path) {
                case "/app/compras":
                    dao.comprar(u.getId(), Params.entero(r, "proveedor", 0), Params.entero(r, "producto", 0),
                            Params.entero(r, "cantidad", 0), new BigDecimal(r.getParameter("costo")));
                    break;
                case "/app/caja":
                    dao.caja(u.getId(), "abrir".equals(r.getParameter("accion")),
                            new BigDecimal(r.getParameter("monto")));
                    break;
                case "/app/anular":
                    if (!u.isAdmin()) {
                        s.sendError(403);
                        return;
                    }
                    dao.anular(Params.entero(r, "id", 0), u.getId());
                    break;
            }
            Params.flash(r, "ok", "Operación registrada");
        } catch (Exception e) {
            Params.flash(r, "error",
                    e instanceof IllegalArgumentException ? e.getMessage() : "No se pudo completar la operación");
        }
        s.sendRedirect(r.getContextPath() + (path.endsWith("anular") ? "/app/ventas" : path));
    }
}
