# Portal de Gestión de Clientes y Licencias – AUTODEV

Aplicación web Jakarta EE para el curso **Desarrollo Web Integrado** (UTP).
Permite:
- Registrar los clientes de AUTODEV.
- Asignarles licencias anuales de sus productos.
- Controlar los vencimientos.
- Exportar reportes a Excel.

- **Alumno:** Anthony Flores – U24221515
- **Curso:** Desarrollo Web Integrado (sección 20061)
- **Versión:** 2.0 (Proyecto Final)

## Tecnologías

| Capa | Tecnología |
|---|---|
| Vista | JSF 4.0 (Mojarra), Facelets, BootsFaces 2.0, Ajax, jQuery |
| Controlador | Managed Beans con CDI (Weld), API REST con Jersey (JAX-RS) |
| Negocio | Patrón Facade, DTO, validaciones con Guava y Apache Commons |
| Persistencia | JPA 3.1 con Hibernate 6, pool HikariCP, patrón DAO, MySQL |
| Reportes | Apache POI (Excel) |
| Registro | SLF4J + Logback |
| Seguridad | BCrypt, filtro de sesión, protección CSRF, cabeceras de seguridad |
| Pruebas | JUnit 5, Mockito, H2 en memoria (TDD) |
| Servidor | Apache Tomcat 10.1, JDK 21, Maven |

## Arquitectura (MVC por capas)

```
Vista (.xhtml + BootsFaces)  →  Managed Bean (@Named)  →  Facade  →  DAO  →  JPA/Hibernate  →  MySQL
jQuery (agenda.js)           →  Recurso REST (/api)    ↗
```

## Estructura

```
src/main/java/pe/utp/autodev/
    bean/          Managed Beans de las pantallas (controladores JSF)
    rest/          API REST: ClienteRecurso, LicenciaRecurso y errores en formato RFC 7807 (ErrorApi)
    controlador/   Servlets: validación del RUC con Ajax y página de diagnóstico
    fachada/       Reglas de negocio (patrón Facade)
    dao/, dao/jpa/ Acceso a datos (patrón DAO) con JPA
    dto/           Objetos de transferencia de datos (patrón DTO)
    entidad/       Entidades JPA: Usuario, Cliente, Producto, Licencia, Pago
    persistencia/  Fábrica del EntityManager
    reporte/       Reportes Excel con Apache POI
    seguridad/     Filtros de sesión, CSRF y cabeceras
    tarea/         Tarea diaria que marca las licencias vencidas
    config/, util/ Configuración externa, claves BCrypt, validación de RUC
src/main/webapp/
    login.xhtml, app/*.xhtml   Pantallas (panel, clientes, licencias, vencimientos, agenda)
    WEB-INF/vistas/diagnostico.jsp  Vista JSP con JSTL (la abre DiagnosticoServlet en /app/diagnostico)
    WEB-INF/plantillas/        Plantilla Facelets
basedatos/      Scripts SQL, respaldo y restauración (.sh y .bat)
config/         Ejemplo de configuración externa
despliegue/     Scripts de despliegue y PLAN_DESPLIEGUE.md
pruebas/        Pruebas de seguridad, su reporte y la colección de Postman
```

## Instalación rápida

1. **Base de datos:**
   ```bash
   mysql -u root -p < basedatos/01_esquema.sql
   mysql -u root -p < basedatos/02_datos.sql
   mysql -u root -p < basedatos/03_vistas_y_procedimientos.sql
   mysql -u root -p < basedatos/05_usuario_aplicacion.sql
   ```
2. **Configuración:** copiar `config/autodev.properties.example` a `~/.autodev/autodev.properties` (en Windows, `C:\Users\<usuario>\.autodev\`) y poner la clave de MySQL.
3. **Compilar y desplegar** (también corre las pruebas):
   - Windows 10: `despliegue\desplegar.bat "C:\apache-tomcat-10.1.62"`
   - Mac/Linux: `./despliegue/desplegar.sh /ruta/de/tomcat`
   - Con Maven: `mvn clean package cargo:run -Dtomcat.home=/ruta/de/tomcat`
4. **Abrir:** `http://localhost:8080/autodev-portal/`

El detalle completo está en [despliegue/PLAN_DESPLIEGUE.md](despliegue/PLAN_DESPLIEGUE.md).

## Usuarios de prueba

| Correo | Clave | Rol |
|---|---|---|
| admin@autodev.pe | admin123 | Administrador (puede anular licencias) |
| ventas@autodev.pe | ventas123 | Vendedor |

## Funcionalidades

| RF | Descripción | Pantalla |
|---|---|---|
| RF01–RF03 | Inicio y cierre de sesión, acceso solo con sesión | Acceso |
| RF04 | Indicadores: clientes, licencias vigentes, por vencer y recaudado | Panel |
| RF05–RF07, RF15 | Registrar, validar el RUC, listar y editar clientes | Clientes |
| RF08–RF11, RF16 | Asignar licencias de un año, listarlas y anularlas | Licencias |
| RF12–RF13 | Licencias vencidas y por vencer, con colores | Vencimientos |
| RF14 | Páginas de error sin detalle técnico | — |
| RF17 | Exportar licencias y vencimientos a Excel | Licencias, Vencimientos |
| RF18 | Marcar como VENCIDA de forma automática | Tarea diaria |
| — | Agenda de contactos con la API REST (GET, POST, PUT) | Agenda |

## API REST

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/clientes` | Lista de clientes |
| GET | `/api/clientes/{id}` | Un cliente (404 si no existe) |
| POST | `/api/clientes` | 201 con el cliente creado y su `Location` (400 si un dato no es válido) |
| PUT | `/api/clientes/{id}` | Cliente actualizado (se envían todos los datos) |
| PATCH | `/api/clientes/{id}` | Cliente actualizado (solo cambian los campos enviados) |
| GET | `/api/licencias` | Todas las licencias |
| GET | `/api/licencias/vencimientos?dias=30` | Licencias que vencen en ese plazo |

La API requiere sesión (sin ella responde 401). Los POST, PUT y PATCH deben enviar la cabecera `X-Requested-With: XMLHttpRequest`.

Los errores salen en formato RFC 7807 (`application/problem+json`), por ejemplo:

```json
{"type": "about:blank", "title": "Not Found", "status": 404, "detail": "El cliente no existe."}
```

La colección [pruebas/postman/AUTODEV_API.postman_collection.json](pruebas/postman/AUTODEV_API.postman_collection.json) tiene 10 peticiones con sus pruebas (inicio de sesión, GET, POST, PUT, PATCH y errores). Se importa en Postman y se ejecuta con "Run collection".

## Pruebas

```bash
mvn test                                 # 71 pruebas unitarias (JUnit 5 + Mockito + H2)
./pruebas/pruebas_seguridad.sh           # 14 pruebas de seguridad sobre la aplicación desplegada
mvn javadoc:javadoc                      # Javadoc en target/reports/apidocs
```

El reporte está en [pruebas/REPORTE_PRUEBAS_SEGURIDAD.md](pruebas/REPORTE_PRUEBAS_SEGURIDAD.md).

## Control de versiones

- `main`: versiones entregadas.
- `develop`: integración.
- `feature/*`: cada parte del proyecto (persistencia, lógica, interfaz, API REST, reportes, seguridad, despliegue).

Cada rama `feature/*` se une a `develop` con un merge `--no-ff`, para que quede registrado en el historial.
