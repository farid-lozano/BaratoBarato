package pe.edu.utp.inventario.servicio;

import java.util.List;

import pe.edu.utp.inventario.dao.MovimientoDAO;
import pe.edu.utp.inventario.modelo.MovimientoStock;

public class MovimientoService {
    private final MovimientoDAO dao;

    public MovimientoService(MovimientoDAO dao) {
        this.dao = dao;
    }

    public void registrar(MovimientoStock.Tipo tipo, int idProducto, int cantidad, String motivo, int idUsuario)
            throws StockInsuficienteException {
        if (tipo == null)
            throw new IllegalArgumentException("Tipo de movimiento inválido.");
        if (idProducto <= 0)
            throw new IllegalArgumentException("Debe seleccionar un producto.");
        if (cantidad <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        MovimientoStock m = new MovimientoStock();
        m.setTipo(tipo);
        m.setIdProducto(idProducto);
        m.setCantidad(cantidad);
        m.setMotivo(motivo == null ? "" : motivo.trim());
        m.setIdUsuario(idUsuario);
        dao.registrar(m);
    }

    public List<MovimientoStock> ultimos(int limite) {
        return dao.ultimos(limite);
    }
}
