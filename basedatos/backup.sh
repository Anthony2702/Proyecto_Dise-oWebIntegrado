#!/usr/bin/env bash
# ============================================================
# Respaldo de la base autodev_db (Mac / Linux)
# Uso:   ./backup.sh [usuario_mysql]      (por defecto: root)
# La clave se pide por teclado; para tareas automaticas exporte MYSQL_PWD.
# Los respaldos se guardan comprimidos en basedatos/backups y se borran a los 30 dias.
# ============================================================
set -euo pipefail

USUARIO="${1:-${MYSQL_USER:-root}}"
BD="autodev_db"
DIR="$(cd "$(dirname "$0")" && pwd)/backups"
mkdir -p "$DIR"
ARCHIVO="$DIR/${BD}_$(date +%Y%m%d_%H%M%S).sql"

CLAVE_OPT="-p"
if [ -n "${MYSQL_PWD+x}" ]; then
    CLAVE_OPT=""
fi

mysqldump -u "$USUARIO" $CLAVE_OPT --single-transaction --routines --triggers --set-gtid-purged=OFF \
          --databases "$BD" > "$ARCHIVO"
gzip "$ARCHIVO"
echo "Respaldo creado: $ARCHIVO.gz"

find "$DIR" -name "${BD}_*.sql.gz" -mtime +30 -delete
