<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ page import="co.edu.sena.inventario.util.Html" %>
<jsp:include page="fragmentos/encabezado.jsp">
    <jsp:param name="titulo" value="Error" />
</jsp:include>

<%
    Object codigoEstado = request.getAttribute("jakarta.servlet.error.status_code");
%>
<div class="tarjeta">
    <h2>Ocurrió un problema</h2>
    <p class="alerta error">
        <% if (codigoEstado != null) { %>
            No fue posible atender la solicitud (código <%= Html.escapar(String.valueOf(codigoEstado)) %>).
        <% } else { %>
            No fue posible atender la solicitud.
        <% } %>
    </p>
    <p>Verifique que la base de datos esté en ejecución y vuelva a intentarlo. Si el problema continúa, contacte al administrador.</p>
    <a class="boton" href="${pageContext.request.contextPath}/productos">Volver al listado</a>
</div>

<%@ include file="fragmentos/pie.jsp" %>
