# Plan de despliegue – Portal AUTODEV

Cómo instalar y poner en marcha el portal en un servidor Apache Tomcat 10.1 con MySQL, en **Windows 10** o en **Mac**.

## 1. Arquitectura de despliegue

```
 Usuario (navegador)
        │  http://servidor:8080/autodev-portal/
        ▼
 ┌──────────────────────────────────────────┐
 │ Apache Tomcat 10.1  (JDK 21)             │
 │  └─ autodev-portal.war                   │
 │      JSF + BootsFaces · API REST /api    │
 │      CDI (Weld) · JPA (Hibernate)        │
 │      Pool de conexiones HikariCP ────────┼──► MySQL 8+ (base autodev_db)
 │  logs/autodev.log  (Logback)             │     usuario autodev_portal
 └──────────────────────────────────────────┘
        ▲
        └── autodev.properties (configuración externa: URL, usuario y clave de MySQL)
```

## 2. Requisitos

| Componente | Versión | Comentario |
|---|---|---|
| Sistema operativo | Windows 10 / macOS / Linux | — |
| Memoria | 4 GB de RAM o más | Tomcat usa alrededor de 512 MB |
| JDK | 21 | Variable `JAVA_HOME` configurada |
| Apache Tomcat | 10.1.x | Jakarta EE 10 (Servlet 6.0) |
| MySQL | 8.0 o superior | Con `mysql` y `mysqldump` en el PATH |
| Apache Maven | 3.9 o superior | Solo para compilar |

## 3. Preparar el servidor

**Windows 10**
1. Instalar el JDK 21 y crear la variable `JAVA_HOME` (por ejemplo `C:\Program Files\Java\jdk-21`).
2. Descomprimir Tomcat 10.1 en `C:\apache-tomcat-10.1.62` y crear `CATALINA_HOME` con esa ruta.
3. Instalar MySQL Server con *MySQL Installer* y agregar su carpeta `bin` al `PATH`.
4. Instalar Maven y agregar su carpeta `bin` al `PATH`.

**Mac (Homebrew)**
```bash
brew install openjdk@21 maven mysql tomcat@10
```
`CATALINA_HOME` es `/opt/homebrew/opt/tomcat@10/libexec`.

## 4. Base de datos

Ejecutar los scripts de la carpeta `basedatos`, en este orden:

| Script | Para qué |
|---|---|
| `01_esquema.sql` | Crea la base `autodev_db`, las 5 tablas, las restricciones y los índices |
| `02_datos.sql` | Datos de prueba (usuarios con claves BCrypt, productos, clientes y licencias) |
| `03_vistas_y_procedimientos.sql` | Vistas de reportes y el procedimiento `sp_marcar_licencias_vencidas` |
| `04_migrar_claves_bcrypt.sql` | Solo si la base viene de la versión 1.0, que tenía claves en texto plano |
| `05_usuario_aplicacion.sql` | Crea el usuario `autodev_portal` con permisos mínimos (cambiar su clave) |

```bash
mysql -u root -p < basedatos/01_esquema.sql
mysql -u root -p < basedatos/02_datos.sql
mysql -u root -p < basedatos/03_vistas_y_procedimientos.sql
mysql -u root -p < basedatos/05_usuario_aplicacion.sql
```

## 5. Configuración externa

Copiar `config/autodev.properties.example` a la carpeta del usuario que ejecuta Tomcat y poner la clave real:

- Windows: `C:\Users\<usuario>\.autodev\autodev.properties`
- Mac/Linux: `~/.autodev/autodev.properties`

```properties
autodev.db.url=jdbc:mysql://localhost:3306/autodev_db?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
autodev.db.usuario=autodev_portal
autodev.db.clave=LA_CLAVE_DEL_USUARIO
```

Para usar otra ruta, iniciar Tomcat con `-Dautodev.config=RUTA` (en la variable `CATALINA_OPTS`).

## 6. Compilar y desplegar

**Opción A – Script (recomendada para el servidor)**

| Sistema | Comando |
|---|---|
| Windows 10 | `despliegue\desplegar.bat "C:\apache-tomcat-10.1.62"` |
| Mac/Linux | `./despliegue/desplegar.sh /opt/homebrew/opt/tomcat@10/libexec` |

El script:
1. Ejecuta `mvn clean package`, que compila y corre las 68 pruebas. Si alguna falla, no despliega.
2. Guarda el WAR que estaba antes como `autodev-portal.war.anterior`.
3. Copia el WAR nuevo a `webapps`; Tomcat lo instala solo.

**Opción B – Maven con Cargo (para probar en el equipo de desarrollo)**

```bash
mvn clean package cargo:run -Dtomcat.home=RUTA_DE_TOMCAT
```

Maven arranca Tomcat con el portal y se detiene con Ctrl+C. Para usar otro puerto, agregar `-Dtomcat.puerto=8090`.

**Opción C – Manual**

Ejecutar `mvn clean package` y copiar `target/autodev-portal.war` a la carpeta `webapps` de Tomcat.

## 7. Verificación después de desplegar

| N° | Verificación | Resultado esperado |
|---|---|---|
| 1 | Abrir `http://localhost:8080/autodev-portal/` | Pantalla de acceso |
| 2 | Ingresar con `admin@autodev.pe` / `admin123` | Panel con los 4 indicadores |
| 3 | Abrir `/app/diagnostico.jsp` (como administrador) | Java 21, Tomcat 10.1 y "conexión OK" con MySQL |
| 4 | Revisar `logs/autodev.log` en Tomcat | "Portal AUTODEV iniciado" y sin errores |
| 5 | Ejecutar `pruebas/pruebas_seguridad.sh` | 14 correctas |

## 8. Respaldo y reversión

- **Antes de cada despliegue:** respaldar la base con `basedatos/backup.bat` (Windows) o `backup.sh` (Mac/Linux).
- **Si la versión nueva falla:**
  - Volver a la anterior con `despliegue\revertir.bat` o `revertir.sh`.
  - Si la base quedó afectada, restaurarla con `restaurar.bat` o `restaurar.sh`.

## 9. Operación

| Tarea | Cómo |
|---|---|
| Registro de eventos | `logs/autodev.log` de Tomcat; se crea un archivo por día y se guardan 30 días |
| Licencias vencidas | La aplicación las marca sola al iniciar y cada 24 horas. También se puede llamar a `CALL sp_marcar_licencias_vencidas(@n);` |
| Sesiones | Expiran a los 30 minutos sin uso |
| Iniciar o detener Tomcat | `bin\startup.bat` / `bin\shutdown.bat` en Windows · `catalina.sh start` / `stop` en Mac |

## 10. Pasos y tiempos estimados

| Paso | Responsable | Tiempo |
|---|---|---|
| Preparar el servidor (JDK, Tomcat, MySQL) | Desarrollador | 30 min |
| Crear la base y el usuario | Desarrollador | 10 min |
| Configuración externa | Desarrollador | 5 min |
| Compilar y desplegar | Desarrollador | 5 min |
| Verificación | Desarrollador y usuario administrador | 10 min |
