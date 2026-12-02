@echo off
REM ============================================================
REM Respaldo de la base autodev_db (Windows 10)
REM Uso:   backup.bat [usuario_mysql]      (por defecto: root)
REM Requiere mysqldump en el PATH (carpeta bin de MySQL Server).
REM Los respaldos se guardan en basedatos\backups y se borran a los 30 dias.
REM ============================================================
setlocal
set USUARIO=%~1
if "%USUARIO%"=="" set USUARIO=root
set BD=autodev_db
set DIR=%~dp0backups
if not exist "%DIR%" mkdir "%DIR%"
for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmmss"') do set FECHA=%%i
set ARCHIVO=%DIR%\%BD%_%FECHA%.sql

mysqldump -u %USUARIO% -p --single-transaction --routines --triggers --set-gtid-purged=OFF --databases %BD% > "%ARCHIVO%"
if errorlevel 1 (
    echo Error al crear el respaldo.
    del "%ARCHIVO%" 2>nul
    exit /b 1
)
echo Respaldo creado: %ARCHIVO%

forfiles /p "%DIR%" /m %BD%_*.sql /d -30 /c "cmd /c del @path" 2>nul
endlocal
