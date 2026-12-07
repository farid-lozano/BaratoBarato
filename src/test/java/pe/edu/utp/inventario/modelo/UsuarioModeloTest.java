package pe.edu.utp.inventario.modelo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioModeloTest {

    @Test
    @DisplayName("Reconocer usuario administrador")
    void reconocerAdministrador() {

        Usuario usuario = new Usuario();

        usuario.setRol("ADMIN");

        assertTrue(usuario.isAdmin());
    }

    @Test
    @DisplayName("Vendedor no es administrador")
    void comprobarVendedor() {

        Usuario usuario = new Usuario();

        usuario.setRol("VENDEDOR");

        assertFalse(usuario.isAdmin());
    }

    @Test
    @DisplayName("Almacen no es administrador")
    void comprobarAlmacen() {

        Usuario usuario = new Usuario();

        usuario.setRol("ALMACEN");

        assertFalse(usuario.isAdmin());
    }

    @Test
    @DisplayName("Usuario sin rol no es administrador")
    void comprobarUsuarioSinRol() {

        Usuario usuario = new Usuario();

        assertFalse(usuario.isAdmin());
    }
}