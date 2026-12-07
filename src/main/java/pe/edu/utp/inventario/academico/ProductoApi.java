package pe.edu.utp.inventario.academico;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import pe.edu.utp.inventario.dao.impl.ProductoDAOJdbc;
import pe.edu.utp.inventario.modelo.Producto;
import pe.edu.utp.inventario.modelo.Usuario;
import pe.edu.utp.inventario.servicio.ProductoService;

@WebServlet("/app/api/productos/*")
public class ProductoApi extends HttpServlet {

    private final Gson gson = new Gson();

    private final ProductoService servicio = new ProductoService(new ProductoDAOJdbc());

    // DTO de consulta: no expone el costo de compra.
    private record ProductoDTO(
            int id,
            String codigo,
            String nombre,
            String categoria,
            BigDecimal precioVenta,
            int stock,
            int stockMinimo,
            boolean bajoStock) {
    }

    private ProductoDTO convertir(Producto p) {

        return new ProductoDTO(
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                p.getCategoria(),
                p.getPrecioVenta(),
                p.getStock(),
                p.getStockMinimo(),
                p.isBajoStock());
    }

    private void responder(
            HttpServletResponse response,
            int estado,
            Object datos) throws IOException {

        response.setStatus(estado);

        response.setContentType(
                "application/json;charset=UTF-8");

        response.getWriter().write(gson.toJson(datos));
    }

    private boolean puedeModificar(
            HttpServletRequest request) {

        var session = request.getSession(false);

        if (session == null) {
            return false;
        }

        Usuario u = (Usuario) session.getAttribute("usuario");

        return u != null && (u.isAdmin()
                || "ALMACEN".equals(u.getRol()));
    }

    private Integer obtenerId(
            HttpServletRequest request) {

        String ruta = request.getPathInfo();

        if (ruta == null || ruta.equals("/")) {
            return null;
        }

        if (!ruta.matches("/[1-9][0-9]*")) {
            throw new IllegalArgumentException(
                    "Identificador invalido");
        }

        return Integer.parseInt(ruta.substring(1));
    }

    // GET: consultar productos.
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        try {

            Integer id = obtenerId(request);

            if (id != null) {

                var producto = servicio.buscar(id);

                if (producto.isEmpty()) {

                    responder(response, 404, Map.of(
                            "mensaje", "Producto no encontrado"));

                    return;
                }

                responder(
                        response, 200,
                        convertir(producto.get()));

                return;
            }

            String texto = request.getParameter("texto");

            String categoria = request.getParameter("categoria");

            Integer idCategoria = categoria == null || categoria.isBlank()
                    ? null
                    : Integer.valueOf(categoria);

            boolean bajoStock = Boolean.parseBoolean(
                    request.getParameter("bajoStock"));

            List<ProductoDTO> productos = servicio
                    .listar(texto, idCategoria, bajoStock)
                    .stream()
                    .map(this::convertir)
                    .toList();

            responder(response, 200, productos);

        } catch (IllegalArgumentException e) {

            responder(response, 400, Map.of(
                    "mensaje", "Parametros invalidos"));

        } catch (Exception e) {

            log("Error consultando productos", e);

            responder(response, 500, Map.of(
                    "mensaje", "Error al consultar productos"));
        }
    }

    // POST: registrar un producto.
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        guardar(request, response, false);
    }

    // PUT: actualizar un producto.
    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        guardar(request, response, true);
    }

    private void guardar(
            HttpServletRequest request,
            HttpServletResponse response,
            boolean actualizar)
            throws IOException {

        if (!puedeModificar(request)) {

            responder(response, 403, Map.of(
                    "mensaje", "No tiene permisos"));

            return;
        }

        String contentType = request.getContentType();

        if (contentType == null
                || !contentType.toLowerCase(
                        java.util.Locale.ROOT).startsWith("application/json")) {

            responder(response, 415, Map.of(
                    "mensaje", "Debe enviar contenido JSON"));

            return;
        }

        try {

            Integer id = obtenerId(request);

            if ((actualizar && id == null)
                    || (!actualizar && id != null)) {

                responder(response, 400, Map.of(
                        "mensaje", "Ruta de producto invalida"));

                return;
            }

            Producto p = gson.fromJson(
                    request.getReader(),
                    Producto.class);

            if (p == null) {

                responder(response, 400, Map.of(
                        "mensaje", "Datos del producto requeridos"));

                return;
            }

            if (actualizar) {

                var existente = servicio.buscar(id);

                if (existente.isEmpty()) {

                    responder(response, 404, Map.of(
                            "mensaje", "Producto no encontrado"));

                    return;
                }

                p.setId(id);

                // El stock solo cambia por movimientos.
                p.setStock(existente.get().getStock());

            } else {

                p.setId(0);
            }

            List<String> errores = servicio.guardar(p);

            if (!errores.isEmpty()) {

                responder(response, 400, Map.of(
                        "errores", errores));

                return;
            }

            responder(
                    response,
                    actualizar ? 200 : 201,
                    Map.of(
                            "mensaje",
                            actualizar
                                    ? "Producto actualizado correctamente"
                                    : "Producto registrado correctamente"));

        } catch (JsonParseException
                | IllegalArgumentException e) {

            responder(response, 400, Map.of(
                    "mensaje", "Datos o formato JSON invalidos"));

        } catch (Exception e) {

            log("Error guardando producto", e);

            responder(response, 500, Map.of(
                    "mensaje", "No se pudo guardar el producto"));
        }
    }
}