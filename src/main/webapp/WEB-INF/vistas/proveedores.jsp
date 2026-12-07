<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp">
            <jsp:param name="titulo" value="Proveedores" />
        </jsp:include>

        <h2>Proveedores</h2>
        <div class="dos-col">
            <section class="panel">
                <table>
                    <thead>
                        <tr>
                            <th>Razón social</th>
                            <th>RUC</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="c" items="${proveedores}">
                            <tr>
                                <td>
                                    <c:out value="${c.razonSocial}" />
                                </td>
                                <td>
                                    <c:out value="${c.ruc}" />
                                </td>
                                <td class="acciones">
                                    <a
                                        href="${pageContext.request.contextPath}/app/proveedores?editar=${c.id}">Editar</a>
                                    <c:if test="${sessionScope.usuario.admin}">
                                        <form method="post" action="${pageContext.request.contextPath}/app/proveedores"
                                            onsubmit="return confirm('¿Eliminar proveedor?');">
                                            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                            <input type="hidden" name="accion" value="eliminar">
                                            <input type="hidden" name="id" value="${c.id}">
                                            <button class="link-peligro" type="submit">Eliminar</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </section>
            <section class="panel">
                <c:if test="${sessionScope.usuario.admin}">
                    <h3>${empty proveedor ? 'Nuevo proveedor' : 'Editar proveedor'}</h3>
                    <form class="formulario" method="post" action="${pageContext.request.contextPath}/app/proveedores">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="accion" value="guardar">
                        <input type="hidden" name="id" value="${empty proveedor ? 0 : proveedor.id}">
                        <label>Razón social *</label>
                        <input name="razonSocial" required maxlength="100"
                            value="<c:out value='${proveedor.razonSocial}'/>">
                        <label>RUC</label>
                        <input name="ruc" required pattern="[0-9]{11}" maxlength="11"
                            value="<c:out value='${proveedor.ruc}'/>">
                        <label>Teléfono</label><input name="telefono" maxlength="20"
                            value="<c:out value='${proveedor.telefono}'/>">
                        <label>Correo</label><input type="email" name="correo" maxlength="80"
                            value="<c:out value='${proveedor.correo}'/>">
                        <div class="botones">
                            <button class="btn btn-primario" type="submit">Guardar</button>
                            <c:if test="${not empty proveedor}"><a class="btn"
                                    href="${pageContext.request.contextPath}/app/proveedores">Cancelar</a></c:if>
                        </div>
                    </form>
                </c:if>
            </section>
        </div>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />