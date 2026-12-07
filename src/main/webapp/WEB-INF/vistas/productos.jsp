<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

            <jsp:include page="/WEB-INF/jspf/header.jsp">
                <jsp:param name="titulo" value="Productos" />
            </jsp:include>

            <div class="barra">

                <h2>Productos</h2>

                <div>

                    <a class="btn" href="${pageContext.request.contextPath}/app/exportar">
                        Imprimir inventario
                    </a>

                    <a class="btn btn-primario" href="${pageContext.request.contextPath}/app/productos?accion=nuevo">
                        + Nuevo producto
                    </a>

                </div>

            </div>

            <form id="formFiltros" class="filtros" method="get"
                action="${pageContext.request.contextPath}/app/productos">

                <input type="text" id="buscarProducto" name="q" placeholder="Buscar por nombre o código"
                    value="<c:out value='${q}'/>" autocomplete="off">

                <select id="filtroCategoria" name="cat">

                    <option value="">
                        Todas las categorías
                    </option>

                    <c:forEach var="c" items="${categorias}">

                        <option value="${c.id}" ${cat==c.id ? 'selected' : '' }>

                            <c:out value="${c.nombre}" />

                        </option>

                    </c:forEach>

                </select>

                <label class="chk">

                    <input type="checkbox" id="filtroStock" name="bajo" value="1" ${bajo ? 'checked' : '' }>

                    Solo stock bajo

                </label>

                <button class="btn" type="submit">
                    Filtrar
                </button>

                <button class="btn" type="button" id="limpiarFiltros">
                    Limpiar
                </button>

            </form>

            <p id="estadoConsulta" class="ayuda" role="status" aria-live="polite"></p>

            <table id="tablaProductos">

                <thead>

                    <tr>

                        <th>Código</th>
                        <th>Producto</th>
                        <th>Categoría</th>
                        <th>Proveedor</th>
                        <th>P. Venta</th>
                        <th>Stock</th>
                        <th>Estado</th>
                        <th>Acciones</th>

                    </tr>

                </thead>

                <tbody id="cuerpoProductos">

                    <c:forEach var="p" items="${productos}">

                        <tr>

                            <td>
                                <c:out value="${p.codigo}" />
                            </td>

                            <td>
                                <c:out value="${p.nombre}" />
                            </td>

                            <td>
                                <c:out value="${p.categoria}" />
                            </td>

                            <td>
                                <c:out value="${empty p.proveedor ? '-' : p.proveedor}" />
                            </td>

                            <td>

                                S/

                                <fmt:formatNumber value="${p.precioVenta}" minFractionDigits="2"
                                    maxFractionDigits="2" />

                            </td>

                            <td>
                                ${p.stock}
                            </td>

                            <td>

                                <span class="etiqueta ${p.bajoStock ? 'et-bajo' : 'et-ok'}">

                                    ${p.bajoStock ? 'Reponer' : 'OK'}

                                </span>

                            </td>

                            <td class="acciones">

                                <a href="${pageContext.request.contextPath}/app/movimientos?producto=${p.id}">
                                    Mover
                                </a>

                                <a href="${pageContext.request.contextPath}/app/productos?accion=editar&id=${p.id}">
                                    Editar
                                </a>

                                <c:if test="${sessionScope.usuario.admin}">

                                    <form method="post" action="${pageContext.request.contextPath}/app/productos"
                                        onsubmit="return confirm('¿Eliminar este producto?');">

                                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">

                                        <input type="hidden" name="accion" value="eliminar">

                                        <input type="hidden" name="id" value="${p.id}">

                                        <button class="link-peligro" type="submit">

                                            Eliminar

                                        </button>

                                    </form>

                                </c:if>

                            </td>

                        </tr>

                    </c:forEach>

                    <c:if test="${empty productos}">

                        <tr>

                            <td colspan="8" class="vacio">

                                No se encontraron productos.

                            </td>

                        </tr>

                    </c:if>

                </tbody>

            </table>

            <script src="${pageContext.request.contextPath}/webjars/jquery/3.7.1/jquery.min.js"></script>

            <script src="${pageContext.request.contextPath}/js/productos-ajax.js"></script>

            <jsp:include page="/WEB-INF/jspf/footer.jsp" />