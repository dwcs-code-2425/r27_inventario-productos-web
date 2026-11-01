<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.edu.sena.inventario.util.Html" %>
<%-- El título llega desde la página que incluye este fragmento (jsp:param) --%>
<%
    String tituloPagina = request.getParameter("titulo");
    if (tituloPagina == null || tituloPagina.isBlank()) {
        tituloPagina = "Gestión de productos";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= Html.escapar(tituloPagina) %> - Inventario</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="cabecera">
    <div class="contenedor">
        <h1>Sistema de Inventario</h1>
        <div class="sub">Módulo de gestión de productos</div>
    </div>
</div>
<div class="menu">
    <div class="contenedor">
        <a href="${pageContext.request.contextPath}/productos">Listado de productos</a>
        <a href="${pageContext.request.contextPath}/productos?accion=nuevo">Registrar producto</a>
    </div>
</div>
<div class="contenedor">
