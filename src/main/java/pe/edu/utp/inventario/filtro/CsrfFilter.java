package pe.edu.utp.inventario.filtro;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*")
public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(
            ServletRequest req,
            ServletResponse res,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        HttpServletResponse response = (HttpServletResponse) res;

        response.setHeader(
                "X-Content-Type-Options", "nosniff");

        response.setHeader(
                "X-Frame-Options", "DENY");

        HttpSession session = request.getSession(true);

        String token = (String) session.getAttribute("csrf");

        if (token == null) {

            byte[] bytes = new byte[24];

            RANDOM.nextBytes(bytes);

            token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(bytes);

            session.setAttribute("csrf", token);
        }

        String metodo = request.getMethod();

        if (!Set.of("GET", "HEAD", "OPTIONS")
                .contains(metodo)) {

            // Token enviado desde Ajax o API REST.
            String recibido = request.getHeader("X-CSRF-Token");

            // Token enviado desde formularios JSP o JSF.
            if (recibido == null || recibido.isBlank()) {

                recibido = request.getParameter("csrf");
            }

            if (recibido == null
                    || !recibido.equals(token)) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Token CSRF invalido");

                return;
            }
        }

        chain.doFilter(req, res);
    }
}