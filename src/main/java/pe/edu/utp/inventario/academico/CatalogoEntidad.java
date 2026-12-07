package pe.edu.utp.inventario.academico;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class CatalogoEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private int id;

    @Column(name = "codigo")
    private String codigo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "id_categoria")
    private int idCategoria;

    @Column(name = "id_proveedor")
    private Integer idProveedor;

    @Column(name = "precio_compra")
    private BigDecimal precioCompra = BigDecimal.ZERO;

    @Column(name = "precio_venta")
    private BigDecimal precioVenta = BigDecimal.ZERO;

    @Column(name = "stock")
    private int stock;

    @Column(name = "stock_minimo")
    private int stockMinimo = 5;

    @Column(name = "activo")
    private boolean activo = true;

    public CatalogoEntidad() {
    }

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

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Integer idProveedor) {
        this.idProveedor = idProveedor;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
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

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Transient
    public boolean isBajoStock() {
        return stock <= stockMinimo;
    }

    @Transient
    public BigDecimal getValorInventario() {
        return precioCompra.multiply(
                BigDecimal.valueOf(stock));
    }

    @Transient
    public BigDecimal getMargenUnitario() {
        return precioVenta.subtract(precioCompra);
    }
}