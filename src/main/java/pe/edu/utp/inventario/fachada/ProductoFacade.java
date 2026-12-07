package pe.edu.utp.inventario.fachada;

import java.util.List;
import java.util.Optional;

import pe.edu.utp.inventario.dao.CategoriaDAO;
import pe.edu.utp.inventario.dao.ProveedorDAO;

import pe.edu.utp.inventario.dao.impl.CategoriaDAOJdbc;
import pe.edu.utp.inventario.dao.impl.ProductoDAOJdbc;
import pe.edu.utp.inventario.dao.impl.ProveedorDAOJdbc;

import pe.edu.utp.inventario.modelo.Producto;
import pe.edu.utp.inventario.modelo.Categoria;
import pe.edu.utp.inventario.modelo.Proveedor;

import pe.edu.utp.inventario.servicio.ProductoService;

/**
 * Patron Facade.
 * Centraliza las operaciones del modulo de productos
 * y simplifica la comunicacion con el controlador.
 */
public class ProductoFacade {

    private final ProductoService productos;
    private final CategoriaDAO categorias;
    private final ProveedorDAO proveedores;

    public ProductoFacade() {

        this.productos = new ProductoService(new ProductoDAOJdbc());

        this.categorias = new CategoriaDAOJdbc();

        this.proveedores = new ProveedorDAOJdbc();
    }

    public record ConsultaProductos(
            List<Producto> productos,
            List<Categoria> categorias) {
    }

    public record DatosFormulario(
            Producto producto,
            List<Categoria> categorias,
            List<Proveedor> proveedores) {
    }

    public ConsultaProductos consultar(
            String texto,
            Integer categoria,
            boolean bajoStock) {

        return new ConsultaProductos(
                productos.listar(
                        texto, categoria, bajoStock),
                categorias.listar());
    }

    public DatosFormulario prepararFormulario(Producto p) {

        return new DatosFormulario(
                p,
                categorias.listar(),
                proveedores.listar());
    }

    public Optional<Producto> buscarProducto(int id) {

        return productos.buscar(id);
    }

    public List<String> guardarProducto(Producto p) {

        return productos.guardar(p);
    }

    public boolean eliminarProducto(int id) {

        return productos.eliminar(id);
    }
}