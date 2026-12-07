package pe.edu.utp.inventario.controlador;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import pe.edu.utp.inventario.dao.impl.UsuarioDAOJdbc;
import pe.edu.utp.inventario.modelo.Usuario;
import pe.edu.utp.inventario.servicio.AuthService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private AuthService auth;

    @Override
    public void init() {
        auth = new AuthService(new UsuarioDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("usuario") != null) {
            resp.sendRedirect(req.getContextPath() + "/app/dashboard");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Usuario> u = auth.autenticar(req.getParameter("usuario"), req.getParameter("password"));
        if (u.isPresent()) {
            req.changeSessionId(); // previene fijacion de sesion
            Usuario sesion = u.get();
            sesion.setPasswordHash(null); // nunca guardar el hash en sesion
            HttpSession s = req.getSession();
            s.setAttribute("usuario", sesion);
            s.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath() + "/app/dashboard");
        } else {
            req.setAttribute("error", "Usuario o contraseña incorrectos.");
            req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, resp);
        }
    }
}
