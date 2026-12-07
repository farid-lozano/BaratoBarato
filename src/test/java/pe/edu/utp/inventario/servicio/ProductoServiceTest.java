package pe.edu.utp.inventario.servicio;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pe.edu.utp.inventario.dao.ProductoDAO;
import pe.edu.utp.inventario.modelo.Producto;

/**
 * Pruebas unitarias con un DAO en memoria.
 * No requiere conexion a MySQL.
 */
class ProductoServiceTest {

    static class ProductoDAOMemoria implements ProductoDAO {

        final List<Producto> datos = new ArrayList<>();

        int sig = 1;

        public List<Producto> listar(
                String t, Integer c, boolean b) {

            return new ArrayList<>(datos);
        }

        public Optional<Producto> buscarPorId(int id) {

            return datos.stream()
                    .filter(p -> p.getId() == id)
                    .findFirst();
        }

        public boolean existeCodigo(
                String codigo, int excluir) {

            return datos.stream().anyMatch(
                    p -> p.getCodigo().equals(codigo)
                            && p.getId() != excluir);
        }

        public void insertar(Producto p) {

            p.setId(sig++);
            datos.add(p);
        }

        public boolean actualizar(Producto p) {

            for (int i = 0; i < datos.size(); i++) {

                Producto anterior = datos.get(i);

                if (anterior.getId() == p.getId()) {

                    p.setStock(anterior.getStock());

                    datos.set(i, p);

                    return true;
                }
            }

            return false;
        }

        public boolean eliminar(int id) {

            return datos.removeIf(p -> p.getId() == id);
        }
    }

    private ProductoDAOMemoria dao;

    private ProductoService servicio;

    private Producto valido() {

        Producto p = new Producto();

        p.setCodigo("abr-010");
        p.setNombre("Fideos 500g");
        p.setIdCategoria(1);

        p.setPrecioCompra(new BigDecimal("2.00"));
        p.setPrecioVenta(new BigDecimal("2.80"));

        p.setStock(10);
        p.setStockMinimo(4);

        return p;
    }

    @BeforeEach
    void preparar() {

        dao = new ProductoDAOMemoria();

        servicio = new ProductoService(dao);
    }

    @Test
    void guardaProductoValidoYNormalizaCodigo() {

        assertTrue(servicio.guardar(valido()).isEmpty());

        assertEquals(1, dao.datos.size());

        assertEquals(
                "ABR-010",
                dao.datos.get(0).getCodigo());
    }

    @Test
    void rechazaPrecioVentaMenorAlDeCompra() {

        Producto p = valido();

        p.setPrecioVenta(new BigDecimal("1.00"));

        assertFalse(servicio.guardar(p).isEmpty());

        assertTrue(dao.datos.isEmpty());
    }

    @Test
    void rechazaCodigoDuplicado() {

        servicio.guardar(valido());

        List<String> errores = servicio.guardar(valido());

        assertEquals(1, errores.size());

        assertEquals(1, dao.datos.size());
    }

    @Test
    void rechazaNombreCortoYSinCategoria() {

        Producto p = valido();

        p.setNombre("ab");
        p.setIdCategoria(0);

        assertEquals(2, servicio.guardar(p).size());
    }

    @Test
    void detectaStockBajoYCalculaValorDeInventario() {

        Producto a = valido();

        Producto b = valido();

        b.setStock(3);

        List<Producto> lista = List.of(a, b);

        assertEquals(
                1,
                servicio.contarBajoStock(lista));

        assertEquals(
                new BigDecimal("26.00"),
                servicio.valorTotalInventario(lista));
    }

    @Test
    void rechazaCodigoInvalido() {

        Producto p = valido();

        p.setCodigo("A!");

        assertFalse(servicio.guardar(p).isEmpty());

        assertTrue(dao.datos.isEmpty());
    }

    @Test
    void rechazaPrecioCompraNegativo() {

        Producto p = valido();

        p.setPrecioCompra(new BigDecimal("-2.00"));

        assertFalse(servicio.guardar(p).isEmpty());

        assertTrue(dao.datos.isEmpty());
    }

    @Test
    void rechazaPrecioVentaNegativo() {

        Producto p = valido();

        p.setPrecioVenta(new BigDecimal("-1.00"));

        assertFalse(servicio.guardar(p).isEmpty());

        assertTrue(dao.datos.isEmpty());
    }

    @Test
    void rechazaStockNegativo() {

        Producto p = valido();

        p.setStock(-10);

        assertFalse(servicio.guardar(p).isEmpty());

        assertTrue(dao.datos.isEmpty());
    }

    @Test
    void actualizaProductoExistente() {

        Producto original = valido();

        assertTrue(servicio.guardar(original).isEmpty());

        Producto editado = valido();

        editado.setId(original.getId());

        editado.setNombre("Fideos Premium 500g");

        editado.setPrecioVenta(new BigDecimal("3.50"));

        assertTrue(servicio.guardar(editado).isEmpty());

        Producto resultado = servicio
                .buscar(original.getId())
                .orElseThrow();

        assertEquals(
                "Fideos Premium 500g",
                resultado.getNombre());

        assertEquals(
                new BigDecimal("3.50"),
                resultado.getPrecioVenta());

        assertEquals(1, dao.datos.size());
    }

    @Test
    void eliminaProductoExistente() {

        Producto p = valido();

        assertTrue(servicio.guardar(p).isEmpty());

        int id = p.getId();

        assertTrue(servicio.eliminar(id));

        assertTrue(servicio.buscar(id).isEmpty());
    }
}