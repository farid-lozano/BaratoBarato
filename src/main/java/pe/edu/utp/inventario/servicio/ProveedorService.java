package pe.edu.utp.inventario.servicio;

import pe.edu.utp.inventario.modelo.Proveedor;
import pe.edu.utp.inventario.dao.impl.ProveedorDAOJdbc;

public class ProveedorService {
    private final ProveedorDAOJdbc dao;

    public ProveedorService(ProveedorDAOJdbc dao) {
        this.dao = dao;
    }

    public void guardar(Proveedor p) {
        validar(p);
        dao.guardar(p);
    }

    public void desactivar(int id) {
        if (id <= 0)
            throw new IllegalArgumentException("ID inválido");
        dao.desactivar(id);
    }

    public static void validar(Proveedor p) {
        if (p.getId() < 0 || p.getRazonSocial().length() < 3 || p.getRazonSocial().length() > 100
                || !p.getRuc().matches("[0-9]{11}") || p.getTelefono().length() > 20 || p.getCorreo().length() > 80
                || (!p.getCorreo().isEmpty() && !p.getCorreo().matches("[^ @]+@[^ @]+[.][^ @]+")))
            throw new IllegalArgumentException("Revise razón social, RUC de 11 dígitos y datos de contacto.");
    }
}
