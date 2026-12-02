# Reporte de pruebas de seguridad

**Sistema:** Portal de Gestión de Clientes y Licencias – AUTODEV
**Curso:** Desarrollo Web Integrado · **Autor:** Anthony Flores
**Fecha:** 01/12/2026

## 1. Objetivo

Comprobar que el portal protege el acceso, la sesión, las claves y los datos frente a los riesgos más comunes de una aplicación web (OWASP Top 10), corregir lo que falle y volver a probar.

## 2. Entorno y herramientas

| Elemento | Versión / detalle |
|---|---|
| Java | OpenJDK 21 |
| Servidor | Apache Tomcat 10.1 |
| Base de datos | MySQL (usuario `autodev_portal` con permisos mínimos) |
| Pruebas de caja negra | `pruebas/pruebas_seguridad.sh` (14 casos con `curl`) |
| Pruebas unitarias | JUnit 5 + Mockito (68 pruebas, ver sección 6) |
| Revisión manual | Navegador (herramientas de desarrollador) y cliente `mysql` |

El script se ejecuta con la aplicación desplegada:

```bash
./pruebas/pruebas_seguridad.sh http://localhost:8080/autodev-portal
```

## 3. Casos de prueba

| Código | Riesgo (OWASP 2021) | Qué se prueba | Resultado esperado |
|---|---|---|---|
| S1 | A01 Control de acceso | Abrir `/app/panel.xhtml` sin sesión | Redirige al login |
| S2 | A01 Control de acceso | Llamar `/api/clientes` sin sesión | 401 en JSON |
| S3 | A07 Autenticación | Ingresar con clave incorrecta | No ingresa |
| S4 | A03 Inyección | Ingresar con `' OR '1'='1` en correo y clave | No ingresa |
| S5 | A07 Autenticación | 6 intentos fallidos seguidos | Bloqueo temporal de 5 minutos |
| S6 | A07 Autenticación | Identificador de sesión antes y después de ingresar | Cambia (sin fijación de sesión) |
| S7 | A05 Configuración | Atributos de la cookie de sesión | `HttpOnly` y `SameSite` |
| S8 | A05 Configuración | Cabeceras de seguridad | `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` |
| S9 | A05 Configuración | `jsessionid` en las URL de la página | No aparece |
| S10 | A01 (CSRF) | `POST /api/clientes` sin la cabecera `X-Requested-With` | 403 |
| S11 | A03 Inyección (XSS) | Registrar razón social `<script>alert(1)</script>` | Se muestra como texto escapado |
| S12 | A01 Control de acceso | Vendedor: botón "Anular" y página de diagnóstico | No ve el botón; diagnóstico 403 |
| S13 | A05 Configuración | Página inexistente | Página de error sin trazas técnicas |
| S14 | A02 Fallas criptográficas | Claves en la tabla `usuario` | Todas son resúmenes BCrypt de 60 caracteres |

## 4. Resultados

### 4.1 Primera ejecución (antes de las correcciones)

| Código | Resultado |
|---|---|
| S1, S2, S3, S4, S6 | OK |
| **S5** | **FALLA**: no había límite de intentos de ingreso |
| **S7** | **FALLA**: la cookie de sesión no tenía `SameSite` |
| **S8** | **FALLA**: no se enviaban cabeceras de seguridad |
| **S9** | **FALLA**: el `jsessionid` aparecía en las direcciones de la página |
| **S10** | **FALLA**: la API aceptaba POST sin la cabecera `X-Requested-With`; se pudo crear un cliente "CSRF" |
| S11, S12, S13, S14 | OK |

**Total: 9 correctas, 5 observaciones.**

### 4.2 Observaciones levantadas

| N° | Observación | Corrección | Archivo |
|---|---|---|---|
| O1 (S5) | Sin límite de intentos de ingreso (fuerza bruta) | Tras 5 intentos fallidos el correo queda bloqueado 5 minutos | `fachada/AutenticacionFacade.java` |
| O2 (S7) | Cookie de sesión sin `SameSite` | `SameSite=strict` para la cookie | `webapp/META-INF/context.xml` |
| O3 (S8) | Sin cabeceras de seguridad | Filtro que agrega `X-Frame-Options`, `X-Content-Type-Options` y `Referrer-Policy` | `seguridad/FiltroCabeceras.java` |
| O4 (S9) | `jsessionid` visible en la URL | La sesión viaja solo en la cookie (`tracking-mode COOKIE`); expira en 30 minutos; cookie `http-only` | `WEB-INF/web.xml` |
| O5 (S10) | La API aceptaba cambios desde cualquier página (CSRF) | POST y PUT a `/api` exigen la cabecera `X-Requested-With: XMLHttpRequest` (jQuery la envía sola) | `seguridad/FiltroAutenticacion.java` |
| O6 (revisión) | La aplicación se conectaba a MySQL como `root` | Usuario `autodev_portal` que solo puede SELECT, INSERT y UPDATE en `autodev_db` (no DELETE ni DROP) | `basedatos/05_usuario_aplicacion.sql` |

### 4.3 Segunda ejecución (después de las correcciones)

Ejecutada con la aplicación conectada como `autodev_portal`:

```
OK     S1   Pagina interna sin sesion redirige al login
OK     S2   API sin sesion responde 401
OK     S3   Clave incorrecta no permite ingresar
OK     S4   Inyeccion SQL en el login es rechazada
OK     S5   Bloqueo temporal tras 5 intentos fallidos
OK     S6   Nuevo identificador de sesion al ingresar
OK     S7   Cookie de sesion con HttpOnly y SameSite
OK     S8   Cabeceras X-Frame-Options y X-Content-Type-Options
OK     S9   Sin jsessionid en las direcciones (URL)
OK     S10  API rechaza POST sin cabecera X-Requested-With (CSRF)
OK     S11  XSS: el codigo HTML ingresado se muestra escapado
OK     S12  Vendedor sin boton Anular y sin acceso al diagnostico (403)
OK     S13  Pagina de error sin trazas tecnicas
OK     S14  Todas las claves en la base estan como resumen BCrypt
Resultado: 14 correctas, 0 con observaciones
```

Verificación del usuario de base de datos con el cliente `mysql`:

| Acción con `autodev_portal` | Resultado |
|---|---|
| `SELECT` en `autodev_db` | Permitido |
| `DELETE FROM pago ...` | `DELETE command denied` |
| `DROP TABLE pago` | `DROP command denied` |
| Leer otra base de datos | `SELECT command denied` |

## 5. Medidas de seguridad del sistema (resumen)

- **Claves:** se guardan con BCrypt (costo 10) y nunca en texto plano (`util/Claves.java`).
- **Inyección SQL:** todas las consultas son JPQL con parámetros (`:ruc`, `:correo`...); no se arma SQL juntando textos.
- **XSS:**
  - JSF escapa todo lo que muestra.
  - En la Agenda (jQuery), la función `seguro()` convierte los datos en texto antes de ponerlos en la página.
- **Control de acceso:**
  - Un filtro protege `/app/*` y `/api/*`.
  - La anulación de licencias se valida también en la fachada, no solo ocultando el botón.
- **Sesión:**
  - Al ingresar se crea un identificador nuevo.
  - La cookie es `HttpOnly` y `SameSite`, y la sesión expira a los 30 minutos.
  - Al cerrar sesión se invalida y las páginas internas no quedan en la caché del navegador.
- **Errores:** el usuario ve mensajes generales; el detalle queda en el log (`logs/autodev.log`, Logback).
- **Configuración:** la clave de MySQL está en un archivo externo (`autodev.properties`), fuera del código.
- **Registro (auditoría):** el log guarda los ingresos, los intentos fallidos, los bloqueos y las anulaciones.

## 6. Pruebas unitarias relacionadas (JUnit 5 + Mockito)

| Clase de prueba | Casos | Qué cubre |
|---|---|---|
| `seguridad/FiltroAutenticacionTest` | 5 | Acceso sin sesión (página y API), CSRF en la API |
| `fachada/AutenticacionYPanelFacadeTest` | 6 | Ingreso correcto e incorrecto, usuario inactivo, bloqueo por intentos |
| `util/ClavesTest` | 4 | Resumen BCrypt, sal distinta, clave correcta e incorrecta |
| `util/ValidadorRucTest` | 11 | Formato de RUC (datos de entrada) |
| `rest/ClienteRecursoTest` | 4 | Códigos HTTP de la API (201, 400, 404) |
| Resto del proyecto | 38 | DAO, fachadas, reportes y configuración |
| **Total** | **68** | Todas correctas (`mvn test`) |

## 7. Conclusión

La primera ejecución encontró 5 observaciones en la configuración de la sesión, las cabeceras, la protección CSRF y el control de intentos de ingreso. A eso se sumó el uso de `root` en la conexión. Todas se corrigieron, y la segunda ejecución pasó los 14 casos con la aplicación conectada con un usuario de permisos mínimos.
