package pe.edu.utp.inventario.servicio;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import pe.edu.utp.inventario.dao.MovimientoDAO;
import pe.edu.utp.inventario.modelo.MovimientoStock;

class MovimientoServiceTest {

    static class MovimientoDAOMemoria implements MovimientoDAO {

        final List<MovimientoStock> registrados = new ArrayList<>();

        int stock = 5;

        public void registrar(MovimientoStock m)
                throws StockInsuficienteException {

            int delta = m.getTipo() == MovimientoStock.Tipo.ENTRADA
                    ? m.getCantidad()
                    : -m.getCantidad();

            if (stock + delta < 0) {
                throw new StockInsuficienteException(
                        "Stock insuficiente");
            }

            stock += delta;
            registrados.add(m);
        }

        public List<MovimientoStock> ultimos(int limite) {
            return registrados;
        }
    }

    @Test
    void entradaIncrementaStock() throws Exception {

        MovimientoDAOMemoria dao = new MovimientoDAOMemoria();

        new MovimientoService(dao).registrar(
                MovimientoStock.Tipo.ENTRADA,
                1, 20, "Compra", 1);

        assertEquals(25, dao.stock);
    }

    @Test
    void salidaMayorAlStockLanzaExcepcion() {

        MovimientoService s = new MovimientoService(new MovimientoDAOMemoria());

        assertThrows(
                StockInsuficienteException.class,
                () -> s.registrar(
                        MovimientoStock.Tipo.SALIDA,
                        1, 99, "Venta", 1));
    }

    @Test
    void cantidadCeroEsInvalida() {

        MovimientoService s = new MovimientoService(new MovimientoDAOMemoria());

        assertThrows(
                IllegalArgumentException.class,
                () -> s.registrar(
                        MovimientoStock.Tipo.ENTRADA,
                        1, 0, "x", 1));
    }

    @Test
    void salidaDisminuyeStock() throws Exception {

        MovimientoDAOMemoria dao = new MovimientoDAOMemoria();

        MovimientoService s = new MovimientoService(dao);

        s.registrar(
                MovimientoStock.Tipo.SALIDA,
                1, 3, "Venta", 1);

        assertEquals(2, dao.stock);
    }

    @Test
    void salidaTotalDejaStockEnCero() throws Exception {

        MovimientoDAOMemoria dao = new MovimientoDAOMemoria();

        MovimientoService s = new MovimientoService(dao);

        s.registrar(
                MovimientoStock.Tipo.SALIDA,
                1, 5, "Venta", 1);

        assertEquals(0, dao.stock);
    }

    @Test
    void cantidadNegativaEsInvalida() {

        MovimientoService s = new MovimientoService(new MovimientoDAOMemoria());

        assertThrows(
                IllegalArgumentException.class,
                () -> s.registrar(
                        MovimientoStock.Tipo.ENTRADA,
                        1, -5, "Compra", 1));
    }

    @Test
    void movimientoFallidoNoModificaStock() {

        MovimientoDAOMemoria dao = new MovimientoDAOMemoria();

        MovimientoService s = new MovimientoService(dao);

        assertThrows(
                StockInsuficienteException.class,
                () -> s.registrar(
                        MovimientoStock.Tipo.SALIDA,
                        1, 10, "Venta", 1));

        assertEquals(5, dao.stock);

        assertTrue(dao.registrados.isEmpty());
    }
}