<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <jsp:include page="/WEB-INF/jspf/header.jsp">
                <jsp:param name="titulo" value="Reportes" />
            </jsp:include>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reportes.css">
            <nav class="tools"><a href="${pageContext.request.contextPath}/app/dashboard">Volver al sistema</a>
                <form method="get"><label for="tipo">Tipo de reporte</label><select id="tipo" name="tipo">
                        <c:forTokens
                            items="inventario,reposicion,valorizacion,entradas,salidas,movimientos,salidas30,ventas"
                            delims="," var="op">
                            <option value="${op}" ${tipo eq op ? 'selected' : '' }>
                                <c:choose>
                                    <c:when test="${op eq 'salidas30'}">Salidas últimos 30 días</c:when>
                                    <c:otherwise>${op}</c:otherwise>
                                </c:choose>
                            </option>
                        </c:forTokens>
                        <option value="compras" ${tipo eq 'compras' ? 'selected' : '' }>Compras a proveedores</option>
                    </select><label>Desde</label><input type="date" name="desde"
                        value="${desde}"><label>Hasta</label><input type="date" name="hasta"
                        value="${hasta}"><button>Generar</button></form><button onclick="window.print()">Imprimir /
                    guardar PDF</button>
            </nav>
            <article class="paper">
                <header>
                    <div>
                        <div class="brand">BARATO <strong>BARATO</strong></div>
                        <p>Minimarket · Av. Los Arces 500, Cayma, Arequipa</p>
                    </div>
                    <div class="stamp">REPORTE INTERNO<br><small>Control de inventario</small></div>
                </header>
                <h1>
                    <c:out value="${tituloReporte}" />
                </h1>
                <div class="meta">
                    <div>Emisión: <strong>${fechaEmision}</strong></div>
                    <div>Responsable: <strong>
                            <c:out value="${sessionScope.usuario.nombreCompleto}" />
                        </strong></div>
                </div>
                <table>
                    <thead>
                        <tr>
                            <c:forEach var="h" items="${cabeceras}">
                                <th>
                                    <c:out value="${h}" />
                                </th>
                            </c:forEach>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="fila" items="${filas}">
                            <tr>
                                <c:forEach var="celda" items="${fila}">
                                    <td>
                                        <c:out value="${celda}" />
                                    </td>
                                </c:forEach>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty filas}">
                            <tr>
                                <td colspan="${cabeceras.size()}">No hay registros para este reporte.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
                <section class="summary"><span>Registros: ${filas.size()}</span>
                    <c:if test="${mostrarTotal}"><strong>Total: ${unidad}
                            <fmt:formatNumber value="${total}" minFractionDigits="${empty unidad ? 0 : 2}"
                                maxFractionDigits="${empty unidad ? 0 : 2}" />
                        </strong></c:if>
                </section>
                <c:if test="${tipo eq 'reposicion'}">
                    <p>Faltante calculado respecto al stock mínimo. Los productos en el límite también se muestran.</p>
                </c:if>
                <c:if test="${tipo eq 'salidas30'}">
                    <p>Indicador de unidades retiradas, no índice contable de rotación.</p>
                </c:if>
                <div class="signature">Firma del responsable</div>
                <footer>Documento de control interno · No válido como comprobante de pago SUNAT.</footer>
            </article>
            <jsp:include page="/WEB-INF/jspf/footer.jsp" />