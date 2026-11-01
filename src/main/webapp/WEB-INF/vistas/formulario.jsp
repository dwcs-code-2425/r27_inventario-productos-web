<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.util.Map, co.edu.sena.inventario.util.Html" %>
<%-- Acción JSP useBean: toma el objeto "producto" que el servlet dejó en la petición --%>
<jsp:useBean id="producto" class="co.edu.sena.inventario.modelo.Producto" scope="request" />
<%
    boolean modoEdicion = producto.getIdProducto() > 0;
    @SuppressWarnings("unchecked")
    Map<String, String> errores = (Map<String, String>) request.getAttribute("errores");
    if (errores == null) {
        errores = new java.util.HashMap<>();
    }
    String titulo = modoEdicion ? "Editar producto" : "Registrar producto";
%>
<jsp:include page="fragmentos/encabezado.jsp">
    <jsp:param name="titulo" value="<%= titulo %>" />
</jsp:include>

<div class="tarjeta">
    <h2><%= titulo %></h2>

    <% if (!errores.isEmpty()) { %>
    <div class="alerta error">Revise los campos marcados e intente de nuevo.</div>
    <% } %>

    <%-- Formulario HTML con método POST: los datos se envían al servlet --%>
    <form method="post" action="${pageContext.request.contextPath}/productos">
        <input type="hidden" name="accion" value="guardar">
        <%-- Acción JSP getProperty: imprime el id (valor numérico, no escrito por el usuario) --%>
        <input type="hidden" name="idProducto" value="<jsp:getProperty name="producto" property="idProducto" />">

        <div class="campo <%= errores.containsKey("codigo") ? "con-error" : "" %>">
            <label for="codigo">Código *</label>
            <input type="text" id="codigo" name="codigo" maxlength="20" required
                   value="<%= Html.escapar(producto.getCodigo()) %>" <%= modoEdicion ? "readonly" : "" %>>
            <% if (modoEdicion) { %><div class="ayuda">El código no se puede modificar.</div><% } %>
            <% if (errores.containsKey("codigo")) { %><div class="msg-error"><%= Html.escapar(errores.get("codigo")) %></div><% } %>
        </div>

        <div class="campo <%= errores.containsKey("nombre") ? "con-error" : "" %>">
            <label for="nombre">Nombre *</label>
            <input type="text" id="nombre" name="nombre" maxlength="100" required
                   value="<%= Html.escapar(producto.getNombre()) %>">
            <% if (errores.containsKey("nombre")) { %><div class="msg-error"><%= Html.escapar(errores.get("nombre")) %></div><% } %>
        </div>

        <div class="campo <%= errores.containsKey("descripcion") ? "con-error" : "" %>">
            <label for="descripcion">Descripción</label>
            <textarea id="descripcion" name="descripcion" rows="3" maxlength="255"><%= Html.escapar(producto.getDescripcion()) %></textarea>
            <% if (errores.containsKey("descripcion")) { %><div class="msg-error"><%= Html.escapar(errores.get("descripcion")) %></div><% } %>
        </div>

        <div class="campo <%= errores.containsKey("precio") ? "con-error" : "" %>">
            <label for="precio">Precio *</label>
            <input type="text" id="precio" name="precio" required inputmode="decimal"
                   value="<%= Html.escapar((String) request.getAttribute("valorPrecio")) %>">
            <div class="ayuda">Use punto decimal. Ejemplo: 85000.50</div>
            <% if (errores.containsKey("precio")) { %><div class="msg-error"><%= Html.escapar(errores.get("precio")) %></div><% } %>
        </div>

        <div class="campo <%= errores.containsKey("stock") ? "con-error" : "" %>">
            <label for="stock">Stock *</label>
            <input type="text" id="stock" name="stock" required inputmode="numeric"
                   value="<%= Html.escapar((String) request.getAttribute("valorStock")) %>">
            <% if (errores.containsKey("stock")) { %><div class="msg-error"><%= Html.escapar(errores.get("stock")) %></div><% } %>
        </div>

        <button type="submit" class="boton"><%= modoEdicion ? "Guardar cambios" : "Registrar producto" %></button>
        <a class="boton secundario" href="${pageContext.request.contextPath}/productos">Cancelar</a>
    </form>
</div>

<%@ include file="fragmentos/pie.jsp" %>
