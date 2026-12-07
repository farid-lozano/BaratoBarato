package pe.edu.utp.inventario.controlador;

import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/app/exportar")
public class ExportarServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/app/reportes?tipo="
                + ("1".equals(req.getParameter("bajo")) ? "reposicion" : "inventario"));
    }
}
