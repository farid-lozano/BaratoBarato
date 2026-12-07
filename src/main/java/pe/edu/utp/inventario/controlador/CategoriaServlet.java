package pe.edu.utp.inventario.controlador;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import pe.edu.utp.inventario.dao.CategoriaDAO;
import pe.edu.utp.inventario.dao.DAOException;
import pe.edu.utp.inventario.dao.impl.CategoriaDAOJdbc;
import pe.edu.utp.inventario.modelo.Categoria;
import pe.edu.utp.inventario.modelo.Usuario;

@WebServlet("/app/categorias")
public class CategoriaServlet extends HttpServlet {
    private CategoriaDAO dao;

    @Override
    public void init() {
        dao = new CategoriaDAOJdbc();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int editar = Params.entero(req, "editar", 0);
        if (editar > 0) {
            dao.buscarPorId(editar).ifPresent(c -> req.setAttribute("categoria", c));
        }
        req.setAttribute("categorias", dao.listar());
        req.getRequestDispatcher("/WEB-INF/vistas/categorias.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        String accion = Params.texto(req, "accion");
        try {
            if ("eliminar".equals(accion)) {
                if (!usuario.isAdmin()) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                dao.eliminar(Params.entero(req, "id", 0));
                Params.flash(req, "ok", "Categoría eliminada.");
            } else {
                String nombre = Params.texto(req, "nombre");
                if (nombre.length() < 3 || nombre.length() > 60) {
                    Params.flash(req, "error", "El nombre debe tener entre 3 y 60 caracteres.");
                } else {
                    Categoria c = new Categoria(Params.entero(req, "id", 0), nombre, Params.texto(req, "descripcion"));
                    if (c.getId() == 0)
                        dao.insertar(c);
                    else
                        dao.actualizar(c);
                    Params.flash(req, "ok", "Categoría guardada.");
                }
            }
        } catch (DAOException e) {
            Params.flash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/app/categorias");
    }
}
