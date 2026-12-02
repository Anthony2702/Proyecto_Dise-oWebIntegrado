#!/usr/bin/env bash
# ============================================================
# Vuelve a la version anterior del portal (Mac / Linux)
# Uso:   ./revertir.sh /ruta/de/apache-tomcat-10.1.x
# ============================================================
set -euo pipefail

TOMCAT="${1:-${CATALINA_HOME:-}}"
if [ ! -f "$TOMCAT/autodev-portal.war.anterior" ]; then
    echo "No hay una version anterior guardada en $TOMCAT"
    exit 1
fi
cp "$TOMCAT/autodev-portal.war.anterior" "$TOMCAT/webapps/autodev-portal.war"
echo "Version anterior restaurada. Tomcat la vuelve a instalar en unos segundos."
