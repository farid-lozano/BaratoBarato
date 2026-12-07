package pe.edu.utp.inventario.dao;

import java.util.List;
import pe.edu.utp.inventario.modelo.MovimientoStock;
import pe.edu.utp.inventario.servicio.StockInsuficienteException;

public interface MovimientoDAO {
    /** Registra el movimiento y actualiza el stock en una sola transaccion. */
    void registrar(MovimientoStock m) throws StockInsuficienteException;

    List<MovimientoStock> ultimos(int limite);
}
