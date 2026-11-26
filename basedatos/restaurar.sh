#!/usr/bin/env bash
# ============================================================
# Restaura un respaldo de autodev_db (Mac / Linux)
# Uso:   ./restaurar.sh backups/autodev_db_AAAAMMDD_HHMMSS.sql.gz [usuario_mysql]
# ATENCION: reemplaza la base de datos actual por la del respaldo.
# ============================================================
set -euo pipefail

if [ $# -lt 1 ]; then
    echo "Uso: $0 <archivo.sql.gz> [usuario_mysql]"
    exit 1
fi
ARCHIVO="$1"
USUARIO="${2:-${MYSQL_USER:-root}}"

CLAVE_OPT="-p"
if [ -n "${MYSQL_PWD+x}" ]; then
    CLAVE_OPT=""
fi

gunzip -c "$ARCHIVO" | mysql -u "$USUARIO" $CLAVE_OPT
echo "Base de datos restaurada desde $ARCHIVO"
