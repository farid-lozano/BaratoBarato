package pe.edu.utp.inventario.servicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import pe.edu.utp.inventario.dao.ProductoDAO;
import pe.edu.utp.inventario.modelo.Producto;

/** Reglas de negocio de productos. Depende de la interfaz ProductoDAO (DIP). */
public class ProductoService {
    private final ProductoDAO dao;

    public ProductoService(ProductoDAO dao) {
        this.dao = dao;
    }

    /** Devuelve la lista de errores de validacion (vacia si todo esta correcto). */
    public List<String> validar(Producto p) {
        List<String> errores = new ArrayList<>();
        if (p.getCodigo() == null || !p.getCodigo().trim().matches("[A-Za-z0-9\\-]{3,20}")) {
            errores.add("El código debe tener entre 3 y 20 caracteres (letras, números o guion).");
        }
        if (p.getNombre() == null || p.getNombre().trim().length() < 3) {
            errores.add("El nombre debe tener al menos 3 caracteres.");
        }
        if (p.getIdCategoria() <= 0) {
            errores.add("Debe seleccionar una categoría.");
        }
        if (p.getPrecioCompra() == null || p.getPrecioCompra().signum() < 0) {
            errores.add("El precio de compra no puede ser negativo.");
        }
        if (p.getPrecioVenta() == null || p.getPrecioVenta().signum() < 0) {
            errores.add("El precio de venta no puede ser negativo.");
        }
        if (p.getPrecioCompra() != null && p.getPrecioVenta() != null
                && p.getPrecioVenta().compareTo(p.getPrecioCompra()) < 0) {
            errores.add("El precio de venta no puede ser menor al precio de compra.");
        }
        if (p.getStock() < 0 || p.getStockMinimo() < 0) {
            errores.add("El stock y el stock minimo no pueden ser negativos.");
        }
        if (errores.isEmpty() && dao.existeCodigo(p.getCodigo().trim(), p.getId())) {
            errores.add("Ya existe otro producto con el código " + p.getCodigo().trim() + ".");
        }
        return errores;
    }

    /** Valida y guarda (inserta o actualiza). Devuelve los errores si los hay. */
    public List<String> guardar(Producto p) {
        p.setCodigo(p.getCodigo() == null ? null : p.getCodigo().trim().toUpperCase());
        p.setNombre(p.getNombre() == null ? null : p.getNombre().trim());
        List<String> errores = validar(p);
        if (!errores.isEmpty())
            return errores;
        if (p.getId() == 0)
            dao.insertar(p);
        else
            dao.actualizar(p);
        return errores;
    }

    public List<Producto> listar(String texto, Integer idCategoria, boolean soloBajoStock) {
        return dao.listar(texto, idCategoria, soloBajoStock);
    }

    public Optional<Producto> buscar(int id) {
        return dao.buscarPorId(id);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public BigDecimal valorTotalInventario(List<Producto> productos) {
        return productos.stream().map(Producto::getValorInventario).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long contarBajoStock(List<Producto> productos) {
        return productos.stream().filter(Producto::isBajoStock).count();
    }
}
