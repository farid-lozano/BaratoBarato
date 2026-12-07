package pe.edu.utp.inventario.controlador;

import java.math.BigDecimal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Utilidades para leer parametros de forma segura y manejar mensajes flash. */
final class Params {
    private Params() {
    }

    static int entero(HttpServletRequest r, String nombre, int defecto) {
        try {
            return Integer.parseInt(r.getParameter(nombre).trim());
        } catch (RuntimeException e) {
            return defecto;
        }
    }

    static Integer enteroOpcional(HttpServletRequest r, String nombre) {
        try {
            int v = Integer.parseInt(r.getParameter(nombre).trim());
            return v > 0 ? v : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    static BigDecimal decimal(HttpServletRequest r, String nombre) {
        try {
            return new BigDecimal(r.getParameter(nombre).trim().replace(',', '.'));
        } catch (RuntimeException e) {
            return null;
        }
    }

    static String texto(HttpServletRequest r, String nombre) {
        String v = r.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    static void flash(HttpServletRequest r, String tipo, String mensaje) {
        HttpSession s = r.getSession();
        s.setAttribute("flashTipo", tipo);
        s.setAttribute("flash", mensaje);
    }
}
