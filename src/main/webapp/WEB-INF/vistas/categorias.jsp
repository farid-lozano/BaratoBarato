<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp">
            <jsp:param name="titulo" value="Categorias" />
        </jsp:include>

        <h2>Categorías</h2>
        <div class="dos-col">
            <section class="panel">
                <table>
                    <thead>
                        <tr>
                            <th>Nombre</th>
                            <th>Descripción</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="c" items="${categorias}">
                            <tr>
                                <td>
                                    <c:out value="${c.nombre}" />
                                </td>
                                <td>
                                    <c:out value="${c.descripcion}" />
                                </td>
                                <td class="acciones">
                                    <a
                                        href="${pageContext.request.contextPath}/app/categorias?editar=${c.id}">Editar</a>
                                    <c:if test="${sessionScope.usuario.admin}">
                                        <form method="post" action="${pageContext.request.contextPath}/app/categorias"
                                            onsubmit="return confirm('¿Eliminar categoría?');">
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
                <h3>${empty categoria ? 'Nueva categoría' : 'Editar categoría'}</h3>
                <form class="formulario" method="post" action="${pageContext.request.contextPath}/app/categorias">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="accion" value="guardar">
                    <input type="hidden" name="id" value="${empty categoria ? 0 : categoria.id}">
                    <label>Nombre *</label>
                    <input name="nombre" required maxlength="60" value="<c:out value='${categoria.nombre}'/>">
                    <label>Descripción</label>
                    <input name="descripcion" maxlength="150" value="<c:out value='${categoria.descripcion}'/>">
                    <div class="botones">
                        <button class="btn btn-primario" type="submit">Guardar</button>
                        <c:if test="${not empty categoria}"><a class="btn"
                                href="${pageContext.request.contextPath}/app/categorias">Cancelar</a></c:if>
                    </div>
                </form>
            </section>
        </div>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />