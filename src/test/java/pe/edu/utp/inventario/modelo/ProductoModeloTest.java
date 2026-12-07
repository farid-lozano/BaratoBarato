package pe.edu.utp.inventario.modelo;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class ProductoModeloTest {

    @Test
    @DisplayName("Detectar stock inferior al minimo")
    void detectarStockBajo() {

        Producto producto = new Producto();

        producto.setStock(3);
        producto.setStockMinimo(10);

        assertTrue(producto.isBajoStock());
    }

    @Test
    @DisplayName("Detectar stock igual al minimo")
    void detectarStockIgualAlMinimo() {

        Producto producto = new Producto();

        producto.setStock(10);
        producto.setStockMinimo(10);

        assertTrue(producto.isBajoStock());
    }

    @Test
    @DisplayName("Comprobar stock suficiente")
    void comprobarStockSuficiente() {

        Producto producto = new Producto();

        producto.setStock(30);
        producto.setStockMinimo(10);

        assertFalse(producto.isBajoStock());
    }

    @Test
    @DisplayName("Calcular valor del inventario")
    void calcularValorInventario() {

        Producto producto = new Producto();

        producto.setPrecioCompra(
                new BigDecimal("5.50"));

        producto.setStock(20);

        assertEquals(
                new BigDecimal("110.00"),
                producto.getValorInventario());
    }

    @Test
    @DisplayName("Calcular inventario sin stock")
    void calcularInventarioSinStock() {

        Producto producto = new Producto();

        producto.setPrecioCompra(
                new BigDecimal("10.00"));

        producto.setStock(0);

        assertEquals(
                new BigDecimal("0.00"),
                producto.getValorInventario());
    }
}