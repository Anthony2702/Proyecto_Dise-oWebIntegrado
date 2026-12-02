<%--
    Pagina de diagnostico (Java Server Pages + JSTL + Expression Language).
    Solo para el administrador: muestra las versiones de Java, Tomcat y MySQL
    y comprueba que la conexion JPA funciona.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="jakarta.persistence.EntityManager" %>
<%@ page import="pe.utp.autodev.dto.UsuarioSesionDTO" %>
<%@ page import="pe.utp.autodev.persistencia.FabricaEntityManager" %>
<%@ page import="pe.utp.autodev.seguridad.FiltroAutenticacion" %>
<%
    // 1. Solo el administrador puede ver esta pagina
    UsuarioSesionDTO usuario = (UsuarioSesionDTO) session.getAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO);
    if (usuario == null || !usuario.isAdministrador()) {
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return;
    }
    // 2. Prueba de conexion: pide la version de MySQL con una consulta nativa
    String versionMysql = null;
    EntityManager em = FabricaEntityManager.obtener().createEntityManager();
    try {
        versionMysql = String.valueOf(em.createNativeQuery("SELECT VERSION()").getSingleResult());
    } catch (RuntimeException ex) {
        application.log("Diagnostico: fallo la conexion a la base de datos", ex);
    } finally {
        em.close();
    }
    // 3. Se pasan los datos a la vista; abajo se muestran con EL (${...}) y JSTL (c:choose)
    request.setAttribute("versionMysql", versionMysql);
    request.setAttribute("versionJava", System.getProperty("java.version"));
    request.setAttribute("usuario", usuario);
%>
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
