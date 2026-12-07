
$(function () {

    "use strict";

    // ========================================
    // AJAX GET - CONSULTA Y FILTROS
    // ========================================

    const filtros = $("#formFiltros");

    if (filtros.length) {

        const buscador = $("#buscarProducto");
        const categoria = $("#filtroCategoria");
        const stock = $("#filtroStock");
        const estado = $("#estadoConsulta");

        let temporizador = null;
        let peticionActual = null;
        let versionConsulta = 0;

        function consultarProductos() {

            clearTimeout(temporizador);

            const version = ++versionConsulta;

            if (peticionActual) {
                peticionActual.abort();
            }

            estado.text("Consultando productos...");

            peticionActual = $.ajax({

                url: filtros.attr("action"),

                type: "GET",

                data: filtros.serialize(),

                dataType: "html",

                cache: false,

                success: function (respuesta) {

                    if (version !== versionConsulta) {
                        return;
                    }

                    const documento = new DOMParser()
                        .parseFromString(respuesta, "text/html");

                    const contenido = documento
                        .getElementById("cuerpoProductos");

                    const destino = document
                        .getElementById("cuerpoProductos");

                    if (!contenido || !destino) {

                        estado.text(
                            "No se pudo actualizar la consulta. Verifique su sesión."
                        );

                        return;
                    }

                    const filas = Array.from(contenido.children)
                        .map(fila =>
                            document.importNode(fila, true)
                        );

                    destino.replaceChildren(...filas);

                    const cantidad = $("#cuerpoProductos tr")
                        .not(":has(td.vacio)")
                        .length;

                    estado.text(
                        cantidad + " producto(s) encontrado(s)."
                    );
                },

                error: function (xhr, status) {

                    if (
                        status === "abort" ||
                        version !== versionConsulta
                    ) {
                        return;
                    }

                    if (xhr.status === 401 || xhr.status === 403) {

                        estado.text(
                            "Sesión vencida o acceso no autorizado."
                        );

                        return;
                    }

                    estado.text(
                        "No se pudo consultar los productos."
                    );
                },

                complete: function () {

                    if (version === versionConsulta) {
                        peticionActual = null;
                    }
                }

            });
        }

        filtros.on("submit", function (evento) {

            evento.preventDefault();

            consultarProductos();
        });

        buscador.on("input", function () {

            clearTimeout(temporizador);

            temporizador = setTimeout(
                consultarProductos, 350
            );
        });

        categoria.on("change", consultarProductos);

        stock.on("change", consultarProductos);

        $("#limpiarFiltros").on("click", function () {

            buscador.val("");

            categoria.val("");

            stock.prop("checked", false);

            consultarProductos();
        });
    }


    // ========================================
    // AJAX POST Y PUT - GESTION DE PRODUCTOS
    // ========================================

    const formulario = $("#formProducto");

    if (!formulario.length) {
        return;
    }

    const boton = $("#btnGuardar");
    const mensaje = $("#mensajeAjax");

    let guardando = false;

    function mostrarMensaje(texto, correcto) {

        mensaje
            .removeClass("alerta-ok alerta-error")
            .addClass(
                correcto
                    ? "alerta alerta-ok"
                    : "alerta alerta-error"
            )
            .text(texto)
            .show();

        if (mensaje.length) {

            mensaje[0].scrollIntoView({
                behavior: "smooth",
                block: "nearest"
            });
        }
    }

    formulario.on("submit", function (evento) {

        evento.preventDefault();

        if (guardando) {
            return;
        }

        if (!this.checkValidity()) {

            this.reportValidity();

            return;
        }

        const campo = function (nombre) {

            return formulario
                .find("[name='" + nombre + "']")
                .val();
        };

        const id = Number(campo("id"));

        const proveedor = campo("idProveedor");

        const producto = {

            codigo: campo("codigo").trim(),

            nombre: campo("nombre").trim(),

            descripcion: campo("descripcion").trim(),

            idCategoria: Number(campo("idCategoria")),

            idProveedor: proveedor
                ? Number(proveedor)
                : null,

            precioCompra: Number(campo("precioCompra")),

            precioVenta: Number(campo("precioVenta")),

            stock: Number(campo("stock") || 0),

            stockMinimo: Number(campo("stockMinimo"))

        };

        if (producto.precioVenta < producto.precioCompra) {

            mostrarMensaje(
                "El precio de venta no puede ser menor al precio de compra.",
                false
            );

            return;
        }

        const metodo = id === 0 ? "POST" : "PUT";

        const api = formulario.attr("data-api");

        const url = id === 0
            ? api
            : api + "/" + id;

        guardando = true;

        boton
            .prop("disabled", true)
            .text("Guardando...");

        mensaje.hide();

        $.ajax({

            url: url,

            type: metodo,

            contentType: "application/json; charset=UTF-8",

            dataType: "json",

            headers: {
                "X-CSRF-Token": campo("csrf")
            },

            data: JSON.stringify(producto),

            success: function (respuesta) {

                mostrarMensaje(
                    respuesta.mensaje ||
                    "Producto guardado correctamente.",
                    true
                );

                setTimeout(function () {

                    window.location.href =
                        formulario.attr("data-retorno");

                }, 1000);
            },

            error: function (xhr) {

                const respuesta = xhr.responseJSON;

                let texto =
                    "No se pudo guardar el producto.";

                if (xhr.status === 401) {

                    texto =
                        "La sesión ha expirado. Inicie sesión nuevamente.";

                } else if (xhr.status === 403) {

                    texto =
                        "No tiene permisos o el token de seguridad ha expirado.";

                } else if (
                    respuesta &&
                    Array.isArray(respuesta.errores)
                ) {

                    texto = respuesta.errores.join(" | ");

                } else if (
                    respuesta && respuesta.mensaje
                ) {

                    texto = respuesta.mensaje;

                } else if (xhr.status === 0) {

                    texto =
                        "No se pudo establecer conexión con el servidor.";
                }

                mostrarMensaje(texto, false);

                guardando = false;

                boton
                    .prop("disabled", false)
                    .text("Guardar");
            }

        });

    });

});
