<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp" />
        <h2>Auditoría de cambios</h2>
        <p class="ayuda">Consulta quién creó, editó o eliminó registros. Compara los valores anteriores y nuevos.</p>
        <form class="filtros"><select name="modulo">
                <option value="">Todos los módulos</option>
                <option>producto</option>
                <option>categoria</option>
                <option>proveedor</option>
                <option>usuario</option>
            </select><input name="actor" placeholder="Usuario exacto"><button class="btn">Filtrar</button></form>
        <div class="panel">
            <table>
                <thead>
                    <tr>
                        <th>Fecha</th>
                        <th>Usuario</th>
                        <th>Módulo</th>
                        <th>Acción</th>
                        <th>Registro</th>
                        <th>Antes</th>
                        <th>Después</th>
                    </tr>
                </thead>
                <tbody>
                    <c:if test="${empty filas}">
                        <tr>
                            <td colspan="7" class="vacio">No hay cambios registrados para estos filtros.</td>
                        </tr>
                    </c:if>
                    <c:forEach var="f" items="${filas}">
                        <tr>
                            <td>
                                <c:out value="${f.fecha}" />
                            </td>
                            <td>
                                <c:out value="${f.usuario}" />
                            </td>
                            <td>
                                <c:out value="${f.modulo}" />
                            </td>
                            <td>
                                <c:out value="${f.accion}" />
                            </td>
                            <td>
                                <c:out value="${f.registro}" />
                            </td>
                            <td>
                                <c:out value="${f.anterior}" />
                            </td>
                            <td>
                                <c:out value="${f.nuevo}" />
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />