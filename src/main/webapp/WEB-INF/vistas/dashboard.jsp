<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <jsp:include page="/WEB-INF/jspf/header.jsp">
                <jsp:param name="titulo" value="Inicio" />
            </jsp:include>

            <h2>Panel de control</h2>
            <p class="ayuda">Resumen operativo · Inventario y gestión comercial</p>
            <div class="tarjetas">
                <div class="tarjeta"><span class="num">${totalProductos}</span><span>Productos activos</span></div>
                <div class="tarjeta ${totalBajoStock > 0 ? 'tarjeta-alerta' : ''}"><span
                        class="num">${totalBajoStock}</span><span>Con stock bajo</span></div>
                <div class="tarjeta"><span class="num">S/
                        <fmt:formatNumber value="${valorInventario}" minFractionDigits="2" maxFractionDigits="2" />
                    </span><span>Valor del inventario (costo)</span></div>
            </div>

            <c:if test="${sessionScope.usuario.admin}">
                <div class="tarjetas">
                    <div class="tarjeta"><span class="num">S/ ${comercial.ingresos}</span><span>Ventas de hoy</span>
                    </div>
                    <div class="tarjeta"><span class="num">${comercial.operaciones}</span><span>Operaciones de
                            hoy</span></div>
                    <div class="tarjeta"><span class="num">S/ ${margen.utilidad}</span><span>Margen bruto de hoy</span>
                    </div>
                </div>
                <section class="panel">
                    <h3>Ventas · últimos siete días</h3>
                    <div class="grafico">
                        <c:forEach var="d" items="${serie}">
                            <div class="columna"><span>S/
                                    <fmt:formatNumber value="${d.monto}" maxFractionDigits="2" />
                                </span>
                                <div class="barra-venta" data-altura="${d.altura}"></div>
                                <span>${d.dia}</span>
                            </div>
                        </c:forEach>
                    </div>
                </section>
            </c:if>
            <div class="dos-col">
                <section class="panel">
                    <h3>Productos por reponer</h3>
                    <c:choose>
                        <c:when test="${empty alertas}">
                            <p class="vacio">Todo el stock está por encima del mínimo.</p>
                        </c:when>
                        <c:otherwise>
                            <table>
                                <thead>
                                    <tr>
                                        <th>Código</th>
                                        <th>Producto</th>
                                        <th>Stock</th>
                                        <th>Mínimo</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="p" items="${alertas}">
                                        <tr>
                                            <td>
                                                <c:out value="${p.codigo}" />
                                            </td>
                                            <td>
                                                <c:out value="${p.nombre}" />
                                            </td>
                                            <td class="rojo">${p.stock}</td>
                                            <td>${p.stockMinimo}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                            <a class="btn" href="${pageContext.request.contextPath}/app/exportar?bajo=1">Imprimir lista
                                de reposición</a>
                        </c:otherwise>
                    </c:choose>
                </section>
                <section class="panel">
                    <h3>Últimos movimientos</h3>
                    <table>
                        <thead>
                            <tr>
                                <th>Fecha</th>
                                <th>Producto</th>
                                <th>Tipo</th>
                                <th>Cant.</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="m" items="${ultimos}">
                                <tr>
                                    <td>${m.fechaTexto}</td>
                                    <td>
                                        <c:out value="${m.producto}" />
                                    </td>
                                    <td><span
                                            class="etiqueta ${m.tipo == 'ENTRADA' ? 'et-ok' : 'et-sal'}">${m.tipo}</span>
                                    </td>
                                    <td>${m.cantidad}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </section>
            </div>

            <script>
                document.querySelectorAll('.barra-venta').forEach(function (barra) {
                    const altura = Number(barra.dataset.altura);

                    barra.style.height = Math.max(0, altura || 0) + 'px';
                });
            </script>

            <jsp:include page="/WEB-INF/jspf/footer.jsp" />