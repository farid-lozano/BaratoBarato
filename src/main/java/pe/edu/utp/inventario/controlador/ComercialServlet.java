package pe.edu.utp.inventario.controlador;

import java.io.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import pe.edu.utp.inventario.dao.impl.ComercialDAO;
import pe.edu.utp.inventario.modelo.Usuario;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet({ "/app/usuarios", "/app/auditoria", "/app/ventas", "/app/boleta" })
public class ComercialServlet extends HttpServlet {
    private final ComercialDAO dao = new ComercialDAO();

    protected void doGet(HttpServletRequest r, HttpServletResponse s) throws IOException, ServletException {
        String vista = r.getServletPath().substring(5);
        Usuario u = (Usuario) r.getSession().getAttribute("usuario");
        try {
            switch (vista) {
                case "usuarios":
                    r.setAttribute("filas", dao.consultar(
                            "SELECT id_usuario,usuario,nombre_completo,rol,activo FROM usuario ORDER BY usuario"));
                    break;
                case "auditoria":
                    r.setAttribute("filas", dao.consultar(
                            "SELECT * FROM auditoria WHERE (?='' OR modulo=?) AND (?='' OR usuario=?) ORDER BY id DESC LIMIT 500",
                            Params.texto(r, "modulo"), Params.texto(r, "modulo"), Params.texto(r, "actor"),
                            Params.texto(r, "actor")));
                    break;
                case "ventas":
                    r.setAttribute("productos", dao.consultar(
                            "SELECT p.id_producto,p.nombre,p.codigo,p.stock,p.precio_venta,c.nombre categoria FROM producto p JOIN categoria c ON c.id_categoria=p.id_categoria WHERE p.activo=1 ORDER BY p.nombre"));
                    r.setAttribute("filas", dao.consultar(
                            "SELECT id,cliente,fecha,total,estado,pago FROM venta WHERE (?=1 OR id_usuario=?) ORDER BY id DESC LIMIT 100",
                            u.isAdmin() ? 1 : 0, u.getId()));
                    break;
                case "boleta":
                    int id = Params.entero(r, "id", 0);
                    var h = dao.consultar(
                            "SELECT v.*,u.usuario FROM venta v JOIN usuario u ON u.id_usuario=v.id_usuario WHERE v.id=? AND (?=1 OR v.id_usuario=?)",
                            id, u.isAdmin() ? 1 : 0, u.getId());
                    if (h.isEmpty()) {
                        s.sendError(404);
                        return;
                    }
                    r.setAttribute("venta", h.get(0));
                    r.setAttribute("filas", dao.consultar(
                            "SELECT nombre,cantidad,precio,cantidad*precio importe FROM venta_detalle WHERE venta_id=?",
                            id));
                    break;
            }
            r.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(r, s);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest r, HttpServletResponse s) throws IOException {
        String path = r.getServletPath();
        Usuario u = (Usuario) r.getSession().getAttribute("usuario");
        try {
            if (path.equals("/app/usuarios")) {
                if ("editar".equals(r.getParameter("accion"))) {
                    int id = Params.entero(r, "id", 0);
                    if (id == u.getId())
                        throw new IllegalArgumentException("No puede modificar su propia cuenta aquí");
                    String rol = Params.texto(r, "rol"), nombre = Params.texto(r, "nombre");
                    if (!Set.of("ADMIN", "ALMACEN", "VENDEDOR").contains(rol) || nombre.isBlank()
                            || nombre.length() > 100)
                        throw new IllegalArgumentException("Datos inválidos");
                    dao.ejecutar("UPDATE usuario SET nombre_completo=?,rol=?,activo=? WHERE id_usuario=?", nombre, rol,
                            "1".equals(r.getParameter("activo")) ? 1 : 0, id);
                    Params.flash(r, "ok", "Cuenta actualizada");
                    s.sendRedirect(r.getContextPath() + path);
                    return;
                }
                String n = Params.texto(r, "nombre"), l = Params.texto(r, "login"), p = Params.texto(r, "password"),
                        rol = Params.texto(r, "rol");
                if (!u.isAdmin() || n.isBlank() || n.length() > 100 || !l.matches("[a-zA-Z0-9_.-]{3,30}")
                        || p.length() < 8 || p.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                        || !Set.of("ADMIN", "ALMACEN", "VENDEDOR").contains(rol))
                    throw new IllegalArgumentException("Datos de cuenta inválidos");
                dao.usuario(n, l, BCrypt.hashpw(p, BCrypt.gensalt(12)), rol);
                Params.flash(r, "ok", "Cuenta creada");
            } else if (path.equals("/app/ventas")) {
                Map<Integer, Integer> items = new TreeMap<>();
                for (var e : r.getParameterMap().entrySet())
                    if (e.getKey().startsWith("qty_")) {
                        int q = Integer.parseInt(e.getValue()[0]);
                        if (q < 0)
                            throw new IllegalArgumentException("Cantidad inválida");
                        if (q > 0)
                            items.put(Integer.parseInt(e.getKey().substring(4)), q);
                    }
                if (items.isEmpty())
                    throw new IllegalArgumentException("Seleccione productos");
                String cliente = Params.texto(r, "cliente");
                if (cliente.length() > 100)
                    throw new IllegalArgumentException("Cliente demasiado largo");
                String pago = Params.texto(r, "pago");
                if (!Set.of("EFECTIVO", "TARJETA", "YAPE", "PLIN").contains(pago))
                    throw new IllegalArgumentException("Pago inválido");
                int id = dao.vender(u.getId(), cliente.isBlank() ? "Público general" : cliente, items, pago);
                s.sendRedirect(r.getContextPath() + "/app/boleta?id=" + id);
                return;
            } else {
                s.sendError(405);
                return;
            }
        } catch (SQLException e) {
            Params.flash(r, "error", "No se pudo guardar. Revise los datos y la actualización SQL.");
        } catch (IllegalArgumentException e) {
            Params.flash(r, "error", e.getMessage());
        }
        s.sendRedirect(r.getContextPath() + path);
    }
}
