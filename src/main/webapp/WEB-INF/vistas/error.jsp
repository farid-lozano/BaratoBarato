<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
    <!DOCTYPE html>
    <html lang="es">

    <head>
        <meta charset="UTF-8">
        <title>Error</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
    </head>

    <body class="fondo-login">
        <section class="login-card">
            <h1>Ups...</h1>
            <p class="sub">Ocurrió un problema al procesar la solicitud.</p>
            <a class="btn btn-primario ancho" href="${pageContext.request.contextPath}/app/dashboard"
                style="text-align:center">Volver al inicio</a>
        </section>
    </body>

    </html>