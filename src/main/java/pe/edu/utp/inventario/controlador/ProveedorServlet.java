package pe.edu.utp.inventario.controlador;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import pe.edu.utp.inventario.modelo.*;
import pe.edu.utp.inventario.dao.impl.ProveedorDAOJdbc;
import pe.edu.utp.inventario.servicio.ProveedorService;

@WebServlet("/app/proveedores")
public class ProveedorServlet extends HttpServlet {
    private final ProveedorDAOJdbc dao = new ProveedorDAOJdbc();
    private final ProveedorService service = new ProveedorService(dao);

    protected void doGet(HttpServletRequest r, HttpServletResponse s) throws ServletException, IOException {
        r.setAttribute("proveedores", dao.listar());
        dao.listar().stream().filter(x -> x.getId() == Params.entero(r, "editar", 0)).findFirst()
                .ifPresent(x -> r.setAttribute("proveedor", x));
        r.getRequestDispatcher("/WEB-INF/vistas/proveedores.jsp").forward(r, s);
    }

    protected void doPost(HttpServletRequest r, HttpServletResponse s) throws IOException {
        if (!((Usuario) r.getSession().getAttribute("usuario")).isAdmin()) {
            s.sendError(403);
            return;
        }
        try {
            int id = Params.entero(r, "id", 0);
            if ("eliminar".equals(r.getParameter("accion")))
                service.desactivar(id);
            else {
                Proveedor x = new Proveedor();
                x.setId(id);
                x.setRazonSocial(Params.texto(r, "razonSocial"));
                x.setRuc(Params.texto(r, "ruc"));
                x.setTelefono(Params.texto(r, "telefono"));
                x.setCorreo(Params.texto(r, "correo"));
                service.guardar(x);
            }
            Params.flash(r, "ok", "Proveedor actualizado.");
        } catch (IllegalArgumentException e) {
            Params.flash(r, "error", e.getMessage());
        } catch (RuntimeException e) {
            Params.flash(r, "error", "No se pudo guardar. Verifique que el RUC no esté duplicado.");
        }
        s.sendRedirect(r.getContextPath() + "/app/proveedores");
    }
}
