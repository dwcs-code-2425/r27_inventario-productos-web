<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.math.BigDecimal, java.text.NumberFormat, java.util.List, java.util.Locale" %>
<%@ page import="co.edu.sena.inventario.modelo.Producto, co.edu.sena.inventario.util.Html" %>
<%!
    // Declaración JSP: método auxiliar disponible en toda la página
    private String formatoMoneda(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        return formato.format(valor);
    }
%>
<%-- Acción JSP include con parámetro: reutiliza el encabezado --%>
<jsp:include page="fragmentos/encabezado.jsp">
    <jsp:param name="titulo" value="Listado de productos" />
</jsp:include>

<div class="tarjeta">
    <h2>Listado de productos</h2>

    <%-- Scriptlet: mensaje de resultado (viene de la sesión a través del servlet) --%>
    <%
        String mensaje = (String) request.getAttribute("mensaje");
        if (mensaje != null) {
            String tipoMensaje = (String) request.getAttribute("tipoMensaje");
    %>
    <div class="alerta <%= Html.escapar(tipoMensaje) %>"><%= Html.escapar(mensaje) %></div>
    <% } %>

    <%-- Formulario HTML con método GET: búsqueda por nombre --%>
    <form class="buscador" method="get" action="${pageContext.request.contextPath}/productos">
        <input type="hidden" name="accion" value="buscar">
        <input type="text" name="q" placeholder="Buscar por nombre..." value="<%= Html.escapar((String) request.getAttribute("criterio")) %>">
        <button type="submit" class="boton">Buscar</button>
        <a class="boton secundario" href="${pageContext.request.contextPath}/productos">Ver todos</a>
        <a class="boton" href="${pageContext.request.contextPath}/productos?accion=nuevo">+ Nuevo producto</a>
    </form>

    <%
        @SuppressWarnings("unchecked")
        List<Producto> productos = (List<Producto>) request.getAttribute("productos");
        if (productos == null || productos.isEmpty()) {
    %>
    <p class="vacio">No se encontraron productos.</p>
    <% } else { %>
    <table class="datos">
        <tr>
            <th>Id</th><th>Código</th><th>Nombre</th>
            <th class="num">Precio</th><th class="num">Stock</th><th>Acciones</th>
        </tr>
        <% for (Producto p : productos) { %>
        <tr>
            <td><%= p.getIdProducto() %></td>
            <td><%= Html.escapar(p.getCodigo()) %></td>
            <td><%= Html.escapar(p.getNombre()) %></td>
            <td class="num"><%= formatoMoneda(p.getPrecio()) %></td>
            <td class="num <%= p.getStock() == 0 ? "agotado" : "" %>"><%= p.getStock() %></td>
            <td class="acciones">
                <a class="boton pequeno" href="${pageContext.request.contextPath}/productos?accion=editar&id=<%= p.getIdProducto() %>">Editar</a>
                <%-- Formulario HTML con método POST: eliminación --%>
                <form method="post" action="${pageContext.request.contextPath}/productos"
                      onsubmit="return confirm('¿Desea eliminar este producto?');">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="idProducto" value="<%= p.getIdProducto() %>">
                    <button type="submit" class="boton pequeno peligro">Eliminar</button>
                </form>
            </td>
        </tr>
        <% } %>
    </table>
    <p>Total de productos mostrados: <strong><%= productos.size() %></strong></p>
    <% } %>
</div>

<%-- Directiva include: el pie de página se inserta al traducir la página --%>
<%@ include file="fragmentos/pie.jsp" %>
