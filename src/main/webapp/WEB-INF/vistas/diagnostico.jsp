<%--
    Vista de diagnostico (Java Server Pages + JSTL + Expression Language).
    Solo muestra los datos que le pasa DiagnosticoServlet (controlador):
    versiones de Java, Tomcat y MySQL. No tiene consultas SQL ni codigo Java.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Diagnóstico - AUTODEV</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/jakarta.faces.resource/css/autodev.css.xhtml?ln=autodev">
</head>
<body class="fondo-acceso">
<main class="tarjeta-acceso">
    <h1 class="marca-acceso">AUTODEV</h1>
    <p class="subtitulo-acceso">Diagnóstico del sistema</p>
    <table class="tabla-diagnostico">
        <tr><th>Java</th><td>${versionJava}</td></tr>
        <tr><th>Servidor</th><td>${pageContext.servletContext.serverInfo}</td></tr>
        <tr>
            <th>MySQL</th>
            <td>
                <c:choose>
                    <c:when test="${not empty versionMysql}">${versionMysql} (conexión OK)</c:when>
                    <c:otherwise><strong>Sin conexión</strong></c:otherwise>
                </c:choose>
            </td>
        </tr>
        <tr><th>Usuario</th><td><c:out value="${usuario.correo}"/> (${usuario.rol})</td></tr>
    </table>
    <p><a href="${pageContext.request.contextPath}/app/panel.xhtml">Volver al panel</a></p>
</main>
</body>
</html>
