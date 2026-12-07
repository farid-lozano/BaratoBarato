package pe.edu.utp.inventario.filtro;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import pe.edu.utp.inventario.modelo.Usuario;
import pe.edu.utp.inventario.config.ConexionBD;
import pe.edu.utp.inventario.dao.impl.UsuarioDAOJdbc;

@WebFilter("/app/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest req,
            ServletResponse res,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        boolean esApi = path.startsWith("/app/api/");

        if (session == null
                || session.getAttribute("usuario") == null) {

            if (esApi) {
                response.sendError(401);
            } else {
                response.sendRedirect(
                        request.getContextPath() + "/login");
            }

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        Usuario u = (Usuario) session.getAttribute("usuario");

        var actual = new UsuarioDAOJdbc()
                .buscarPorUsuario(u.getUsuario());

        if (actual.isEmpty()
                || !actual.get().getRol().equals(u.getRol())) {

            session.invalidate();

            if (esApi) {
                response.sendError(401);
            } else {
                response.sendRedirect(
                        request.getContextPath() + "/login");
            }

            return;
        }

        String rol = u.getRol();

        if (!Set.of("ADMIN", "ALMACEN", "VENDEDOR")
                .contains(rol)) {

            response.sendError(403);
            return;
        }

        // Permisos de la nueva API REST.
        if (esApi) {

            boolean lectura = "GET".equalsIgnoreCase(request.getMethod());

            if ("VENDEDOR".equals(rol) && !lectura) {
                response.sendError(403);
                return;
            }
        }

        // Permisos originales del sistema.
        if (!u.isAdmin() && Set.of(
                "/app/usuarios",
                "/app/auditoria",
                "/app/anular").contains(path)) {

            response.sendError(403);
            return;
        }

        if ("VENDEDOR".equals(rol)
                && !esApi
                && !Set.of(
                        "/app/ventas",
                        "/app/boleta",
                        "/app/logout",
                        "/app/dashboard",
                        "/app/caja",
                        "/app/catalogo.xhtml").contains(path)) {

            response.sendError(403);
            return;
        }

        if ("ALMACEN".equals(rol)
                && Set.of(
                        "/app/ventas",
                        "/app/boleta",
                        "/app/caja").contains(path)) {

            response.sendError(403);
            return;
        }

        if ("VENDEDOR".equals(rol)
                && path.equals("/app/dashboard")) {

            response.sendRedirect(
                    request.getContextPath() + "/app/ventas");

            return;
        }

        // Identifica al responsable de la auditoria.
        ConexionBD.ACTOR.set(u.getUsuario());

        try {
            chain.doFilter(req, res);
        } finally {
            ConexionBD.ACTOR.remove();
        }
    }
}