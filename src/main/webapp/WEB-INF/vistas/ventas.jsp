<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp" />
        <h2>Punto de venta</h2>
        <form method="post" class="panel"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Cliente
                (opcional)</label><input name="cliente" maxlength="100"><label>Buscar producto o categoría</label><input
                id="buscar"
                oninput="document.querySelectorAll('.producto-venta').forEach(x=>x.hidden=!x.textContent.toLowerCase().includes(this.value.toLowerCase()))">
            <table>
                <thead>
                    <tr>
                        <th>Código</th>
                        <th>Producto</th>
                        <th>Categoría</th>
                        <th>Stock</th>
                        <th>Precio S/</th>
                        <th>Cantidad</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${productos}">
                        <tr class="producto-venta">
                            <td>
                                <c:out value="${p.codigo}" />
                            </td>
                            <td>
                                <c:out value="${p.nombre}" />
                            </td>
                            <td>
                                <c:out value="${p.categoria}" />
                            </td>
                            <td>${p.stock}</td>
                            <td>${p.precio_venta}</td>
                            <td><input type="number" name="qty_${p.id_producto}" min="0" max="${p.stock}" value="0"
                                    required data-precio="${p.precio_venta}" oninput="total()"></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table><label>Método de pago</label><select name="pago">
                <option>EFECTIVO</option>
                <option>TARJETA</option>
                <option>YAPE</option>
                <option>PLIN</option>
            </select><label>Efectivo recibido (referencial)</label><input id="recibido" type="number" min="0"
                step="0.01" oninput="total()">
            <p>Vuelto referencial: S/ <span id="vuelto">0.00</span></p>
            <h3>Total S/ <span id="total">0.00</span></h3><button class="btn btn-primario">Confirmar venta y emitir
                boleta</button>
        </form>
        <script>function total() { let t = 0; document.querySelectorAll('[data-precio]').forEach(x => t += Number(x.value) * Number(x.dataset.precio)); document.getElementById('total').textContent = t.toFixed(2); document.getElementById('vuelto').textContent = Math.max(0, Number(document.getElementById('recibido').value) - t).toFixed(2) }</script>
        <h2>Ventas recientes</h2>
        <div class="panel">
            <table>
                <c:forEach var="f" items="${filas}">
                    <tr>
                        <td>${f.id}</td>
                        <td>
                            <c:out value="${f.cliente}" />
                        </td>
                        <td>${f.fecha}</td>
                        <td>S/ ${f.total}</td>
                        <td>${f.estado} / ${f.pago}</td>
                        <td>
                            <c:if test="${sessionScope.usuario.admin and f.estado eq 'EMITIDA'}">
                                <form method="post" action="anular" onsubmit="return confirm('¿Anular venta?')"><input
                                        type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden"
                                        name="id" value="${f.id}"><button class="btn">Anular</button></form>
                            </c:if><a href="boleta?id=${f.id}">Ver boleta</a>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </div>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />