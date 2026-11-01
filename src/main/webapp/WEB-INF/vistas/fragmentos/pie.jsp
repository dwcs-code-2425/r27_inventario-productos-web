<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    // Declaración JSP: constante de la página
    private static final String VERSION_APLICACION = "1.0.0";
%>
</div>
<div class="pie">
    Inventario v<%= VERSION_APLICACION %> &middot; Servlets + JSP + JDBC &middot; <%= java.time.Year.now() %>
</div>
</body>
</html>
