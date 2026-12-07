<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp" />
        <h2>Compras a proveedores</h2>
        <form method="post" class="panel"><input type="hidden" name="csrf"
                value="${sessionScope.csrf}"><label>Proveedor</label><select name="proveedor">
                <c:forEach var="p" items="${proveedores}">
                    <option value="${p.id_proveedor}">
                        <c:out value="${p.razon_social}" />
                    </option>
                </c:forEach>
            </select><label>Producto</label><select name="producto">
                <c:forEach var="p" items="${productos}">
                    <option value="${p.id_producto}">
                        <c:out value="${p.nombre}" />
                    </option>
                </c:forEach>
            </select><label>Cantidad</label><input type="number" name="cantidad" min="1" required><label>Costo unitario
                S/</label><input type="number" name="costo" min="0" step="0.01" required><button
                class="btn btn-primario ancho">Registrar compra y actualizar stock</button></form>
        <section class="panel">
            <h3>Historial de compras</h3>
            <table>
                <tr>
                    <th>Número</th>
                    <th>Fecha</th>
                    <th>Proveedor</th>
                    <th>Producto</th>
                    <th>Cantidad</th>
                    <th>Costo</th>
                    <th>Total</th>
                </tr>
                <c:forEach var="f" items="${filas}">
                    <tr>
                        <td>${f.id}</td>
                        <td>${f.fecha}</td>
                        <td>
                            <c:out value="${f.razon_social}" />
                        </td>
                        <td>
                            <c:out value="${f.nombre}" />
                        </td>
                        <td>${f.cantidad}</td>
                        <td>${f.costo}</td>
                        <td>${f.total}</td>
                    </tr>
                </c:forEach>
            </table>
        </section>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />