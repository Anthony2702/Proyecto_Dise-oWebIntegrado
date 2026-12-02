@echo off
REM ============================================================
REM Vuelve a la version anterior del portal (Windows 10)
REM Uso:   revertir.bat "C:\apache-tomcat-10.1.62"
REM ============================================================
setlocal
set "TOMCAT=%~1"
if "%TOMCAT%"=="" set "TOMCAT=%CATALINA_HOME%"
if not exist "%TOMCAT%\autodev-portal.war.anterior" (
    echo No hay una version anterior guardada en %TOMCAT%
    exit /b 1
)
copy /Y "%TOMCAT%\autodev-portal.war.anterior" "%TOMCAT%\webapps\autodev-portal.war" >nul
echo Version anterior restaurada. Tomcat la vuelve a instalar en unos segundos.
endlocal
