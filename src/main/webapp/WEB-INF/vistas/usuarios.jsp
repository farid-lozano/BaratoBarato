<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp" />
        <h2>Usuarios y permisos</h2>
        <form class="formulario" method="post"><input type="hidden" name="csrf"
                value="${sessionScope.csrf}"><label>Nombre completo</label><input name="nombre" required
                maxlength="100"><label>Usuario</label><input name="login" required><label>Contraseña</label><input
                name="password" type="password" minlength="8" required><label>Rol</label><select name="rol">
                <option>VENDEDOR</option>
                <option>ALMACEN</option>
                <option>ADMIN</option>
            </select><button class="btn btn-primario ancho">Crear cuenta</button></form>
        <div class="panel">
            <table>
                <thead>
                    <tr>
                        <th>usuario</th>
                        <th>nombre_completo</th>
                        <th>rol</th>
                        <th>activo</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="f" items="${filas}">
                        <tr>
                            <td>
                                <c:out value="${f.usuario}" />
                            </td>
                            <td>
                                <c:out value="${f.nombre_completo}" />
                            </td>
                            <td>
                                <c:out value="${f.rol}" />
                            </td>
                            <td>
                                <c:out value="${f.activo}" />
                            </td>
                            <td>
                                <c:if test="${f.id_usuario ne sessionScope.usuario.id}">
                                    <details>
                                        <summary>Editar</summary>
                                        <form method="post"><input type="hidden" name="csrf"
                                                value="${sessionScope.csrf}"><input type="hidden" name="accion"
                                                value="editar"><input type="hidden" name="id"
                                                value="${f.id_usuario}"><label>Nombre</label><input name="nombre"
                                                required
                                                value="<c:out value='${f.nombre_completo}'/>"><label>Rol</label><select
                                                name="rol">
                                                <option selected>${f.rol}</option>
                                                <option>ADMIN</option>
                                                <option>ALMACEN</option>
                                                <option>VENDEDOR</option>
                                            </select><label>Estado</label><select name="activo">
                                                <option value="1">Activo</option>
                                                <option value="0">Inactivo</option>
                                            </select><button class="btn">Guardar</button></form>
                                    </details>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />