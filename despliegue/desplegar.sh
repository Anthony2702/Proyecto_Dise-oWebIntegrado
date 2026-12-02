#!/usr/bin/env bash
# ============================================================
# Compila el portal y lo despliega en Tomcat 10.1 (Mac / Linux)
# Uso:   ./desplegar.sh /ruta/de/apache-tomcat-10.1.x
#        (o sin argumento si CATALINA_HOME ya esta definido)
# Guarda una copia del WAR anterior para poder volver atras (revertir.sh).
# ============================================================
set -euo pipefail

TOMCAT="${1:-${CATALINA_HOME:-}}"
if [ -z "$TOMCAT" ] || [ ! -d "$TOMCAT/webapps" ]; then
    echo "Indique la carpeta de Tomcat. Ejemplo: ./desplegar.sh /opt/apache-tomcat-10.1.62"
    exit 1
fi

cd "$(dirname "$0")/.."
echo "1. Compilando y ejecutando las pruebas (mvn clean package)..."
mvn -q clean package

if [ -f "$TOMCAT/webapps/autodev-portal.war" ]; then
    echo "2. Guardando la version anterior en $TOMCAT/autodev-portal.war.anterior"
    cp "$TOMCAT/webapps/autodev-portal.war" "$TOMCAT/autodev-portal.war.anterior"
fi

echo "3. Copiando el WAR a $TOMCAT/webapps"
cp target/autodev-portal.war "$TOMCAT/webapps/"
echo "Listo. En unos segundos Tomcat lo instala: http://localhost:8080/autodev-portal/"
