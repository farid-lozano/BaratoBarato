package pe.edu.utp.inventario.modelo;

import java.math.BigDecimal;

public class Producto {
    private int id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int idCategoria;
    private String categoria;
    private Integer idProveedor;
    private String proveedor;
    private BigDecimal precioCompra = BigDecimal.ZERO;
    private BigDecimal precioVenta = BigDecimal.ZERO;
    private int stock;
    private int stockMinimo = 5;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String d) {
        this.descripcion = d;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int id) {
        this.idCategoria = id;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String c) {
        this.categoria = c;
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Integer id) {
        this.idProveedor = id;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String p) {
        this.proveedor = p;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal p) {
        this.precioCompra = p;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal p) {
        this.precioVenta = p;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int s) {
        this.stockMinimo = s;
    }

    /** Regla de negocio: alerta cuando el stock llega o baja del minimo. */
    public boolean isBajoStock() {
        return stock <= stockMinimo;
    }

    public BigDecimal getValorInventario() {
        return precioCompra.multiply(BigDecimal.valueOf(stock));
    }
}
