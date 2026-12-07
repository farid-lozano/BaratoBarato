<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp">
            <jsp:param name="titulo" value="Movimientos" />
        </jsp:include>

        <h2>Entradas y salidas de mercadería</h2>
        <div class="dos-col">
            <section class="panel">
                <h3>Registrar movimiento</h3>
                <form class="formulario" method="post" action="${pageContext.request.contextPath}/app/movimientos">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <label>Producto *</label>
                    <select name="idProducto" required>
                        <option value="">Seleccione...</option>
                        <c:forEach var="p" items="${productos}">
                            <option value="${p.id}" ${idSel==p.id ? 'selected' : '' }>
                                <c:out value="${p.codigo} - ${p.nombre}" /> (stock: ${p.stock})
                            </option>
                        </c:forEach>
                    </select>
                    <div class="fila">
                        <div><label>Tipo *</label>
                            <select name="tipo" required>
                                <option value="ENTRADA">Entrada (compra / recepción)</option>
                                <option value="SALIDA">Salida (merma / ajuste)</option>
                            </select>
                        </div>
                        <div><label>Cantidad *</label>
                            <input name="cantidad" type="number" min="1" required>
                        </div>
                    </div>
                    <label>Motivo</label>
                    <input name="motivo" maxlength="150" placeholder="Ej: Recepción de pedido, venta de mostrador">
                    <div class="botones"><button class="btn btn-primario" type="submit">Registrar</button></div>
                </form>
            </section>
            <section class="panel">
                <h3>Historial reciente</h3><a class="btn"
                    href="${pageContext.request.contextPath}/app/reportes?tipo=movimientos">Imprimir historial</a>
                <table>
                    <thead>
                        <tr>
                            <th>Fecha</th>
                            <th>Producto</th>
                            <th>Tipo</th>
                            <th>Cant.</th>
                            <th>Usuario</th>
                            <th>Reporte</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${movimientos}">
                            <tr>
                                <td>${m.fechaTexto}</td>
                                <td>
                                    <c:out value="${m.producto}" />
                                </td>
                                <td><span class="etiqueta ${m.tipo == 'ENTRADA' ? 'et-ok' : 'et-sal'}">${m.tipo}</span>
                                </td>
                                <td>${m.cantidad}</td>
                                <td>
                                    <c:out value="${m.usuario}" />
                                </td>
                                <td><a href="reportes?tipo=movimiento&amp;id=${m.id}">Imprimir</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </section>
        </div>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />