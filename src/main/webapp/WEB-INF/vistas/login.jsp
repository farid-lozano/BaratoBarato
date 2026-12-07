<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html lang="es">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Ingresar | Inventario BARATO BARATO</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
        </head>

        <body class="fondo-login">
            <section class="login-card">
                <h1>BARATO BARATO</h1>
                <p class="sub">Sistema de Inventario Web</p>
                <c:if test="${not empty error}">
                    <div class="alerta alerta-error">
                        <c:out value="${error}" />
                    </div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <label for="usuario">Usuario</label>
                    <input id="usuario" name="usuario" type="text" required maxlength="30" autofocus>
                    <label for="password">Contraseña</label>
                    <input id="password" name="password" type="password" required maxlength="60">
                    <button type="submit" class="btn btn-primario ancho">Ingresar</button>
                </form>
            </section>
        </body>

        </html>