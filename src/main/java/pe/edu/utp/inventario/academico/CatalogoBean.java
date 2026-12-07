package pe.edu.utp.inventario.academico;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Named("catalogoBean")
@RequestScoped
public class CatalogoBean {

    @Inject
    private CatalogoJpa catalogoJpa;

    private List<CatalogoEntidad> productos = new ArrayList<>();

    private String texto = "";

    private boolean soloBajoStock;

    @PostConstruct
    public void inicializar() {
        cargarProductos();
    }

    public void cargarProductos() {

        productos = catalogoJpa.buscar(texto);

        if (soloBajoStock) {
            productos = productos.stream()
                    .filter(CatalogoEntidad::isBajoStock)
                    .toList();
        }
    }

    public void buscar() {
        cargarProductos();
    }

    public void limpiar() {

        texto = "";
        soloBajoStock = false;

        cargarProductos();
    }

    public List<CatalogoEntidad> getProductos() {
        return productos;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public boolean isSoloBajoStock() {
        return soloBajoStock;
    }

    public void setSoloBajoStock(boolean soloBajoStock) {
        this.soloBajoStock = soloBajoStock;
    }

    public int getTotalProductos() {
        return productos.size();
    }

    public long getTotalBajoStock() {

        return productos.stream()
                .filter(CatalogoEntidad::isBajoStock)
                .count();
    }

    public long getTotalUnidades() {

        return productos.stream()
                .mapToLong(CatalogoEntidad::getStock)
                .sum();
    }

    public BigDecimal getValorInventario() {

        return productos.stream()
                .map(CatalogoEntidad::getValorInventario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}