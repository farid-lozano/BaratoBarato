package pe.edu.utp.inventario.servicio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import pe.edu.utp.inventario.modelo.Proveedor;

class ProveedorServiceTest {

    private Proveedor ejemplo() {

        Proveedor p = new Proveedor();

        p.setRazonSocial("Comercial Misti");

        p.setRuc("20987654323");

        p.setTelefono("");

        p.setCorreo("");

        return p;
    }

    @Test
    void valido() {

        assertDoesNotThrow(
                () -> ProveedorService.validar(ejemplo()));
    }

    @Test
    void rucInvalido() {

        Proveedor p = ejemplo();

        p.setRuc("123");

        assertThrows(
                IllegalArgumentException.class,
                () -> ProveedorService.validar(p));
    }

    @Test
    void rucConLetrasEsInvalido() {

        Proveedor p = ejemplo();

        p.setRuc("ABCDEFGHIJK");

        assertThrows(
                IllegalArgumentException.class,
                () -> ProveedorService.validar(p));
    }
}