<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <jsp:include page="/WEB-INF/jspf/header.jsp" />
        <h2>Control de caja</h2>
        <p class="ayuda">Las ventas emitidas se suman automáticamente. El administrador ve el total del negocio; el
            vendedor, sus propias ventas.</p>
        <div class="tarjetas">
            <c:forTokens items="total,efectivo,yape,plin,tarjeta" delims="," var="k">
                <div class="tarjeta"><span class="num">S/ ${resumen[k]}</span><span>${k eq 'total' ? 'Ventas de hoy' :
                        k}</span></div>
            </c:forTokens>
        </div>
        <form method="post" class="panel"><input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <c:choose>
                <c:when test="${empty abierta}">
                    <h3>Caja cerrada</h3><input type="hidden" name="accion" value="abrir"><label>Fondo inicial para dar
                        vuelto (S/)</label><input type="number" name="monto" min="0" step="0.01" value="0"
                        required><button class="btn btn-primario ancho">Abrir caja</button>
                </c:when>
                <c:otherwise>
                    <h3>Caja abierta</h3>
                    <p>Fondo inicial: S/ ${abierta.inicial}</p>
                    <p>Efectivo esperado de esta sesión: S/ ${abierta.efectivo_actual}</p><input type="hidden"
                        name="accion" value="cerrar"><label>Efectivo físico contado (S/)</label><input type="number"
                        name="monto" min="0" step="0.01" required><button class="btn btn-primario ancho">Cerrar
                        caja</button>
                </c:otherwise>
            </c:choose>
        </form>
        <section class="panel">
            <h3>Mis sesiones de caja</h3>
            <table>
                <tr>
                    <th>Apertura</th>
                    <th>Cierre</th>
                    <th>Inicial</th>
                    <th>Esperado</th>
                    <th>Contado</th>
                    <th>Diferencia</th>
                </tr>
                <c:forEach var="f" items="${filas}">
                    <tr>
                        <td>${f.apertura}</td>
                        <td>${f.cierre}</td>
                        <td>${f.inicial}</td>
                        <td>${f.esperado}</td>
                        <td>${f.contado}</td>
                        <td>${empty f.cierre ? "Abierta" : f.contado-f.esperado}</td>
                    </tr>
                </c:forEach>
            </table>
        </section>
        <jsp:include page="/WEB-INF/jspf/footer.jsp" />