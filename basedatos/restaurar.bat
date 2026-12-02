@echo off
REM ============================================================
REM Restaura un respaldo de autodev_db (Windows 10)
REM Uso:   restaurar.bat backups\autodev_db_AAAAMMDD_HHMMSS.sql [usuario_mysql]
REM ATENCION: reemplaza la base de datos actual por la del respaldo.
REM ============================================================
setlocal
if "%~1"=="" (
    echo Uso: restaurar.bat ^<archivo.sql^> [usuario_mysql]
    exit /b 1
)
set USUARIO=%~2
if "%USUARIO%"=="" set USUARIO=root
mysql -u %USUARIO% -p < "%~1"
if errorlevel 1 (
    echo Error al restaurar.
    exit /b 1
)
echo Base de datos restaurada desde %~1
endlocal
