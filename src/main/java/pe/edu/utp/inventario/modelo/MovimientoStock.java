package pe.edu.utp.inventario.modelo;

import java.time.LocalDateTime;

public class MovimientoStock {
    public enum Tipo {
        ENTRADA, SALIDA
    }

    private int id;
    private int idProducto;
    private String producto;
    private int idUsuario;
    private String usuario;
    private Tipo tipo;
    private int cantidad;
    private String motivo;
    private LocalDateTime fecha;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int id) {
        this.idProducto = id;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String p) {
        this.producto = p;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int id) {
        this.idUsuario = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String u) {
        this.usuario = u;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int c) {
        this.cantidad = c;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String m) {
        this.motivo = m;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime f) {
        this.fecha = f;
    }

    /** Para mostrar la fecha en JSP sin depender de conversores. */
    public String getFechaTexto() {
        return fecha == null ? "" : fecha.toString().replace('T', ' ').substring(0, 16);
    }
}
