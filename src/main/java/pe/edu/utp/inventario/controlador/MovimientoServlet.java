package pe.edu.utp.inventario.controlador;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import pe.edu.utp.inventario.dao.impl.MovimientoDAOJdbc;
import pe.edu.utp.inventario.dao.impl.ProductoDAOJdbc;
import pe.edu.utp.inventario.modelo.MovimientoStock;
import pe.edu.utp.inventario.modelo.Usuario;
import pe.edu.utp.inventario.servicio.MovimientoService;
import pe.edu.utp.inventario.servicio.ProductoService;
import pe.edu.utp.inventario.servicio.StockInsuficienteException;

/** Registro de entradas y salidas de mercaderia. */
@WebServlet("/app/movimientos")
public class MovimientoServlet extends HttpServlet {
    private MovimientoService movimientos;
    private ProductoService productos;

    @Override
    public void init() {
        movimientos = new MovimientoService(new MovimientoDAOJdbc());
        productos = new ProductoService(new ProductoDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("productos", productos.listar(null, null, false));
        req.setAttribute("movimientos", movimientos.ultimos(30));
        req.setAttribute("idSel", Params.entero(req, "producto", 0));
        req.getRequestDispatcher("/WEB-INF/vistas/movimientos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        try {
            MovimientoStock.Tipo tipo = MovimientoStock.Tipo.valueOf(Params.texto(req, "tipo"));
            movimientos.registrar(tipo,
                    Params.entero(req, "idProducto", 0),
                    Params.entero(req, "cantidad", 0),
                    Params.texto(req, "motivo"),
                    usuario.getId());
            Params.flash(req, "ok", "Movimiento registrado: el stock fue actualizado.");
        } catch (StockInsuficienteException | IllegalArgumentException e) {
            Params.flash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/app/movimientos");
    }
}
