@echo off
REM ============================================================
REM Compila el portal y lo despliega en Tomcat 10.1 (Windows 10)
REM Uso:   desplegar.bat "C:\apache-tomcat-10.1.62"
REM        (o sin argumento si CATALINA_HOME ya esta definido)
REM Guarda una copia del WAR anterior para poder volver atras (revertir.bat).
REM ============================================================
setlocal
set "TOMCAT=%~1"
if "%TOMCAT%"=="" set "TOMCAT=%CATALINA_HOME%"
if not exist "%TOMCAT%\webapps" (
    echo Indique la carpeta de Tomcat. Ejemplo: desplegar.bat "C:\apache-tomcat-10.1.62"
    exit /b 1
)

cd /d "%~dp0.."
echo 1. Compilando y ejecutando las pruebas (mvn clean package)...
call mvn -q clean package
if errorlevel 1 (
    echo Fallo la compilacion o alguna prueba. No se desplego nada.
    exit /b 1
)

if exist "%TOMCAT%\webapps\autodev-portal.war" (
    echo 2. Guardando la version anterior en %TOMCAT%\autodev-portal.war.anterior
    copy /Y "%TOMCAT%\webapps\autodev-portal.war" "%TOMCAT%\autodev-portal.war.anterior" >nul
)

echo 3. Copiando el WAR a %TOMCAT%\webapps
copy /Y "target\autodev-portal.war" "%TOMCAT%\webapps\" >nul
echo Listo. En unos segundos Tomcat lo instala: http://localhost:8080/autodev-portal/
endlocal
