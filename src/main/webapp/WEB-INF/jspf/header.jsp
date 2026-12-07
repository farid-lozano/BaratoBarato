<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!DOCTYPE html>
        <html lang="es">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>${param.titulo} | Inventario BARATO BARATO</title>

            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
        </head>

        <body>

            <header class="topbar">

                <div class="marca">
                    BARATO BARATO
                    <span>GESTIÓN COMERCIAL</span>
                </div>

                <nav>

                    <c:if test="${sessionScope.usuario.rol ne 'VENDEDOR'}">

                        <a href="${pageContext.request.contextPath}/app/dashboard">
                            Inicio
                        </a>

                        <a href="${pageContext.request.contextPath}/app/productos">
                            Productos
                        </a>

                        <a href="${pageContext.request.contextPath}/app/categorias">
                            Categorías
                        </a>

                        <a href="${pageContext.request.contextPath}/app/movimientos">
                            Movimientos
                        </a>

                        <a href="${pageContext.request.contextPath}/app/proveedores">
                            Proveedores
                        </a>

                        <a href="${pageContext.request.contextPath}/app/reportes">
                            Reportes
                        </a>

                    </c:if>

                    <a href="${pageContext.request.contextPath}/app/catalogo.xhtml">
                        Catálogo
                    </a>

                    <c:if test="${sessionScope.usuario.rol ne 'ALMACEN'}">

                        <a href="${pageContext.request.contextPath}/app/ventas">
                            Ventas
                        </a>

                    </c:if>

                    <c:if test="${sessionScope.usuario.admin}">

                        <a href="${pageContext.request.contextPath}/app/usuarios">
                            Usuarios
                        </a>

                        <a href="${pageContext.request.contextPath}/app/auditoria">
                            Auditoría
                        </a>

                    </c:if>

                    <c:if test="${sessionScope.usuario.rol ne 'VENDEDOR'}">

                        <a href="${pageContext.request.contextPath}/app/compras">
                            Compras
                        </a>

                    </c:if>

                    <c:if test="${sessionScope.usuario.rol ne 'ALMACEN'}">

                        <a href="${pageContext.request.contextPath}/app/caja">
                            Caja
                        </a>

                    </c:if>

                </nav>

            </header>

            <div class="barra-superior">

                <div class="usuario">

                    <c:out value="${sessionScope.usuario.nombreCompleto}" />

                    (
                    <c:out value="${sessionScope.usuario.rol}" />)

                    <a class="btn-salir" href="${pageContext.request.contextPath}/app/logout">
                        Salir
                    </a>

                </div>

            </div>

            <main class="contenedor">

                <c:if test="${not empty sessionScope.flash}">

                    <div class="alerta ${sessionScope.flashTipo == 'ok' ? 'alerta-ok' : 'alerta-error'}">

                        <c:out value="${sessionScope.flash}" />

                    </div>

                    <c:remove var="flash" scope="session" />
                    <c:remove var="flashTipo" scope="session" />

                </c:if>