<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <jsp:include page="/WEB-INF/jspf/header.jsp">
            <jsp:param name="titulo" value="Producto" />
        </jsp:include>

        <h2>${producto.id == 0 ? 'Nuevo producto' : 'Editar producto'}</h2>

        <c:if test="${not empty errores}">
            <div class="alerta alerta-error">
                <ul>
                    <c:forEach var="e" items="${errores}">
                        <li>
                            <c:out value="${e}" />
                        </li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>

        <!-- Mensajes de respuesta de la API REST -->
        <div id="mensajeAjax" style="display:none;" role="alert" aria-live="polite"></div>

        <form id="formProducto" class="formulario" method="post"
            action="${pageContext.request.contextPath}/app/productos"
            data-api="${pageContext.request.contextPath}/app/api/productos"
            data-retorno="${pageContext.request.contextPath}/app/productos">

            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="accion" value="guardar">
            <input type="hidden" name="id" value="${producto.id}">

            <div class="fila">

                <div>
                    <label>Código *</label>

                    <input name="codigo" required maxlength="20" value="<c:out value='${producto.codigo}'/>">
                </div>

                <div>
                    <label>Nombre *</label>

                    <input name="nombre" required maxlength="100" value="<c:out value='${producto.nombre}'/>">
                </div>

            </div>

            <label>Descripción</label>

            <input name="descripcion" maxlength="200" value="<c:out value='${producto.descripcion}'/>">

            <div class="fila">

                <div>

                    <label>Categoría *</label>

                    <select name="idCategoria" required>

                        <option value="">Seleccione...</option>

                        <c:forEach var="c" items="${categorias}">

                            <option value="${c.id}" ${producto.idCategoria==c.id ? 'selected' : '' }>

                                <c:out value="${c.nombre}" />

                            </option>

                        </c:forEach>

                    </select>

                </div>

                <div>

                    <label>Proveedor</label>

                    <select name="idProveedor">

                        <option value="">Sin proveedor</option>

                        <c:forEach var="pr" items="${proveedores}">

                            <option value="${pr.id}" ${producto.idProveedor==pr.id ? 'selected' : '' }>

                                <c:out value="${pr.razonSocial}" />

                            </option>

                        </c:forEach>

                    </select>

                </div>

            </div>

            <div class="fila">

                <div>

                    <label>Precio compra (S/) *</label>

                    <input name="precioCompra" type="number" step="0.01" min="0" required
                        value="${producto.precioCompra}">

                </div>

                <div>

                    <label>Precio venta (S/) *</label>

                    <input name="precioVenta" type="number" step="0.01" min="0" required
                        value="${producto.precioVenta}">

                </div>

            </div>

            <div class="fila">

                <div>

                    <label>
                        Stock ${producto.id == 0 ? 'inicial' : '(solo lectura)'}
                    </label>

                    <input name="stock" type="number" min="0" step="1" value="${producto.stock}" ${producto.id==0 ? ''
                        : 'readonly' }>

                </div>

                <div>

                    <label>Stock mínimo *</label>

                    <input name="stockMinimo" type="number" min="0" step="1" required value="${producto.stockMinimo}">

                </div>

            </div>

            <p class="ayuda">
                El stock de un producto existente cambia solo con entradas
                y salidas (menú Movimientos).
            </p>

            <div class="botones">

                <button id="btnGuardar" class="btn btn-primario" type="submit">
                    Guardar
                </button>

                <a class="btn" href="${pageContext.request.contextPath}/app/productos">
                    Cancelar
                </a>

            </div>

        </form>

        <!-- jQuery local mediante Maven WebJars -->
        <script src="${pageContext.request.contextPath}/webjars/jquery/3.7.1/jquery.min.js"></script>

        <!-- Comunicación Ajax con la API REST -->
        <script src="${pageContext.request.contextPath}/js/productos-ajax.js"></script>

        <jsp:include page="/WEB-INF/jspf/footer.jsp" />