package pe.edu.utp.inventario.controlador;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pe.edu.utp.inventario.fachada.ProductoFacade;
import pe.edu.utp.inventario.modelo.Producto;
import pe.edu.utp.inventario.modelo.Usuario;

/**
 * Controlador MVC de productos.
 * Utiliza el patron Facade para acceder
 * a las operaciones del negocio.
 */
@WebServlet("/app/productos")
public class ProductoServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(ProductoServlet.class);

    private ProductoFacade fachada;

    @Override
    public void init() {

        fachada = new ProductoFacade();
    }

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String accion = Params.texto(req, "accion");

        switch (accion) {

            case "nuevo":

                mostrarFormulario(req, resp, new Producto());

                break;

            case "editar":

                Optional<Producto> p = fachada.buscarProducto(
                        Params.entero(req, "id", 0));

                if (p.isPresent()) {

                    mostrarFormulario(req, resp, p.get());

                } else {

                    Params.flash(
                            req, "error",
                            "El producto no existe.");

                    resp.sendRedirect(
                            req.getContextPath()
                                    + "/app/productos");
                }

                break;

            default:

                listar(req, resp);
        }
    }

    private void listar(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String q = Params.texto(req, "q");

        Integer cat = Params.enteroOpcional(req, "cat");

        boolean bajo = "1".equals(req.getParameter("bajo"));

        var consulta = fachada.consultar(q, cat, bajo);

        req.setAttribute(
                "productos", consulta.productos());

        req.setAttribute(
                "categorias", consulta.categorias());

        req.setAttribute("q", q);
        req.setAttribute("cat", cat);
        req.setAttribute("bajo", bajo);

        req.getRequestDispatcher(
                "/WEB-INF/vistas/productos.jsp")
                .forward(req, resp);
    }

    private void mostrarFormulario(
            HttpServletRequest req,
            HttpServletResponse resp,
            Producto p)
            throws ServletException, IOException {

        var datos = fachada.prepararFormulario(p);

        req.setAttribute(
                "producto", datos.producto());

        req.setAttribute(
                "categorias", datos.categorias());

        req.setAttribute(
                "proveedores", datos.proveedores());

        req.getRequestDispatcher(
                "/WEB-INF/vistas/producto-form.jsp")
                .forward(req, resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String accion = Params.texto(req, "accion");

        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");

        if ("eliminar".equals(accion)) {

            if (!usuario.isAdmin()) {

                resp.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Solo el administrador puede eliminar productos");

                return;
            }

            boolean ok = fachada.eliminarProducto(
                    Params.entero(req, "id", 0));

            log.info(
                    "Usuario {} elimino producto: {}",
                    usuario.getUsuario(), ok);

            Params.flash(
                    req,
                    ok ? "ok" : "error",
                    ok
                            ? "Producto eliminado."
                            : "No se pudo eliminar el producto.");

            resp.sendRedirect(
                    req.getContextPath()
                            + "/app/productos");

            return;
        }

        Producto p = new Producto();

        p.setId(Params.entero(req, "id", 0));

        p.setCodigo(Params.texto(req, "codigo"));

        p.setNombre(Params.texto(req, "nombre"));

        p.setDescripcion(
                Params.texto(req, "descripcion"));

        p.setIdCategoria(
                Params.entero(req, "idCategoria", 0));

        p.setIdProveedor(
                Params.enteroOpcional(req, "idProveedor"));

        p.setPrecioCompra(
                Params.decimal(req, "precioCompra"));

        p.setPrecioVenta(
                Params.decimal(req, "precioVenta"));

        p.setStock(
                Params.entero(req, "stock", 0));

        p.setStockMinimo(
                Params.entero(req, "stockMinimo", 5));

        List<String> errores = fachada.guardarProducto(p);

        if (errores.isEmpty()) {

            Params.flash(
                    req, "ok",
                    "Producto guardado correctamente.");

            resp.sendRedirect(
                    req.getContextPath()
                            + "/app/productos");

        } else {

            req.setAttribute("errores", errores);

            mostrarFormulario(req, resp, p);
        }
    }
}