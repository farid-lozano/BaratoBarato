<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <html lang="es">

        <head>
            <title>Boleta interna</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reportes.css">
        </head>

        <body>
            <nav class="tools"><a href="ventas">Volver a ventas</a><button onclick="window.print()">Imprimir /
                    PDF</button></nav>
            <main class="paper">
                <h1>BARATO BARATO</h1>
                <p>Av. Los Arces 500, Cayma, Arequipa</p>
                <h2>Boleta interna N° ${venta.id}</h2>
                <p>Fecha: ${venta.fecha} | Vendedor:
                    <c:out value="${venta.usuario}" />
                </p>
                <p>Estado: ${venta.estado} | Pago: ${venta.pago}</p>
                <p>Cliente:
                    <c:out value="${venta.cliente}" />
                </p>
                <div class="panel">
                    <table>
                        <thead>
                            <tr>
                                <th>nombre</th>
                                <th>cantidad</th>
                                <th>precio</th>
                                <th>importe</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="f" items="${filas}">
                                <tr>
                                    <td>
                                        <c:out value="${f.nombre}" />
                                    </td>
                                    <td>
                                        <c:out value="${f.cantidad}" />
                                    </td>
                                    <td>
                                        <c:out value="${f.precio}" />
                                    </td>
                                    <td>
                                        <c:out value="${f.importe}" />
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <h2>Total S/ ${venta.total}</h2>
                <footer>No válido como comprobante tributario SUNAT.</footer>
            </main>
        </body>

        </html>