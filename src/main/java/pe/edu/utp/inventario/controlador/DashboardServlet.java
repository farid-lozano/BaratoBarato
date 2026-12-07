package pe.edu.utp.inventario.controlador;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import pe.edu.utp.inventario.dao.impl.MovimientoDAOJdbc;
import pe.edu.utp.inventario.dao.impl.ProductoDAOJdbc;
import pe.edu.utp.inventario.modelo.Producto;
import pe.edu.utp.inventario.servicio.MovimientoService;
import pe.edu.utp.inventario.servicio.ProductoService;

@WebServlet("/app/dashboard")
public class DashboardServlet extends HttpServlet {
    private ProductoService productos;
    private MovimientoService movimientos;

    @Override
    public void init() {
        productos = new ProductoService(new ProductoDAOJdbc());
        movimientos = new MovimientoService(new MovimientoDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Producto> todos = productos.listar(null, null, false);
        req.setAttribute("totalProductos", todos.size());
        req.setAttribute("totalBajoStock", productos.contarBajoStock(todos));
        req.setAttribute("valorInventario", productos.valorTotalInventario(todos));
        req.setAttribute("alertas", productos.listar(null, null, true));
        req.setAttribute("ultimos", movimientos.ultimos(5));
        var u = (pe.edu.utp.inventario.modelo.Usuario) req.getSession().getAttribute("usuario");
        if (u.isAdmin())
            try {
                var dao = new pe.edu.utp.inventario.dao.impl.ComercialDAO();
                req.setAttribute("comercial", dao.consultar(
                        "SELECT COALESCE(SUM(total),0) ingresos, COUNT(*) operaciones FROM venta WHERE DATE(fecha)=CURRENT_DATE AND estado='EMITIDA'")
                        .get(0));
                req.setAttribute("margen", dao.consultar(
                        "SELECT COALESCE(SUM(d.cantidad*(d.precio-d.costo)),0) utilidad FROM venta_detalle d JOIN venta v ON v.id=d.venta_id WHERE DATE(v.fecha)=CURRENT_DATE AND v.estado='EMITIDA'")
                        .get(0));
                var dias = dao.consultar(
                        "SELECT DATE(fecha) dia,SUM(total) monto FROM venta WHERE fecha>=CURRENT_DATE-INTERVAL 6 DAY AND estado='EMITIDA' GROUP BY DATE(fecha)");
                var serie = new java.util.ArrayList<java.util.Map<String, Object>>();
                double max = 1;
                for (var x : dias)
                    max = Math.max(max, ((Number) x.get("monto")).doubleValue());
                for (int i = 6; i >= 0; i--) {
                    String dia = java.time.LocalDate.now(java.time.ZoneId.of("America/Lima")).minusDays(i).toString();
                    double monto = 0;
                    for (var x : dias)
                        if (dia.equals(x.get("dia").toString()))
                            monto = ((Number) x.get("monto")).doubleValue();
                    serie.add(java.util.Map.of("dia", dia.substring(5), "monto", monto, "altura",
                            Math.round(monto / max * 145)));
                }
                req.setAttribute("serie", serie);
            } catch (java.sql.SQLException e) {
                throw new ServletException(e);
            }
        req.getRequestDispatcher("/WEB-INF/vistas/dashboard.jsp").forward(req, resp);
    }
}
