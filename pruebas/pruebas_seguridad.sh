#!/usr/bin/env bash
# ============================================================
# Pruebas de seguridad del portal AUTODEV (caja negra, con curl)
#
# Uso:   ./pruebas_seguridad.sh [url_base]
#        url_base por defecto: http://localhost:8080/autodev-portal
# En Windows 10 se ejecuta desde Git Bash.
#
# ATENCION: la prueba S11 registra un cliente de prueba (RUC 20999999991).
# Ejecutar sobre una base de prueba o restaurar un respaldo despues.
# ============================================================
URL="${1:-http://localhost:8080/autodev-portal}"
TMP="$(mktemp -d)"
OK=0; FALLA=0

resultado() {   # $1 codigo, $2 descripcion, $3 0=ok / otro=falla
    if [ "$3" -eq 0 ]; then OK=$((OK+1)); printf "OK     %-4s %s\n" "$1" "$2";
    else FALLA=$((FALLA+1)); printf "FALLA  %-4s %s\n" "$1" "$2"; fi
}

login() {       # $1 jar, $2 correo, $3 clave  -> deja la cabecera de respuesta en $TMP/login.txt
    curl -s -c "$1" -b "$1" -o /dev/null "$URL/login.xhtml"
    curl -s -c "$1" -b "$1" -D "$TMP/login.txt" -o "$TMP/login.html" \
        --data-urlencode "frmLogin=frmLogin" --data-urlencode "input_frmLogin:correo=$2" \
        --data-urlencode "input_frmLogin:clave=$3" --data-urlencode "frmLogin:btnIngresar=" \
        --data-urlencode "jakarta.faces.ViewState=stateless" "$URL/login.xhtml"
}

echo "Pruebas de seguridad - $URL - $(date '+%d/%m/%Y %H:%M')"
echo "-----------------------------------------------------------------"

# S1 Control de acceso: pagina interna sin sesion
c=$(curl -s -o /dev/null -w '%{http_code} %{redirect_url}' "$URL/app/panel.xhtml")
[[ "$c" == 302*login.xhtml ]]; resultado S1 "Pagina interna sin sesion redirige al login" $?

# S2 Control de acceso: API sin sesion
c=$(curl -s -o /dev/null -w '%{http_code}' "$URL/api/clientes")
[ "$c" = 401 ]; resultado S2 "API sin sesion responde 401" $?

# S3 Autenticacion: clave incorrecta
login "$TMP/j3" admin@autodev.pe clave-incorrecta
! grep -qi "^Location:.*panel" "$TMP/login.txt"; resultado S3 "Clave incorrecta no permite ingresar" $?

# S4 Inyeccion SQL en el login
login "$TMP/j4" "' OR '1'='1" "' OR '1'='1"
! grep -qi "^Location:.*panel" "$TMP/login.txt"; resultado S4 "Inyeccion SQL en el login es rechazada" $?

# S5 Fuerza bruta: bloqueo despues de 5 intentos fallidos
for i in 1 2 3 4 5; do login "$TMP/j5" bloqueo@prueba.pe mala$i; done
login "$TMP/j5" bloqueo@prueba.pe mala6
grep -q "Demasiados intentos" "$TMP/login.html"; resultado S5 "Bloqueo temporal tras 5 intentos fallidos" $?

# S6 Fijacion de sesion: el identificador cambia al ingresar
curl -s -c "$TMP/j6" -o /dev/null "$URL/login.xhtml"
antes=$(grep JSESSIONID "$TMP/j6" | awk '{print $7}')
login "$TMP/j6" admin@autodev.pe admin123
despues=$(grep JSESSIONID "$TMP/j6" | awk '{print $7}')
[ -n "$despues" ] && [ "$antes" != "$despues" ]; resultado S6 "Nuevo identificador de sesion al ingresar" $?

# S7 Cookie de sesion protegida (HttpOnly y SameSite)
curl -s -D "$TMP/h7.txt" -o /dev/null "$URL/login.xhtml"
grep -i "set-cookie: JSESSIONID" "$TMP/h7.txt" | grep -qi "httponly" \
  && grep -i "set-cookie: JSESSIONID" "$TMP/h7.txt" | grep -qi "samesite"
resultado S7 "Cookie de sesion con HttpOnly y SameSite" $?

# S8 Cabeceras de seguridad
curl -s -D "$TMP/h8.txt" -o /dev/null "$URL/login.xhtml"
grep -qi "x-frame-options: DENY" "$TMP/h8.txt" && grep -qi "x-content-type-options: nosniff" "$TMP/h8.txt"
resultado S8 "Cabeceras X-Frame-Options y X-Content-Type-Options" $?

# S9 El identificador de sesion no aparece en las URL
curl -s -o "$TMP/p9.html" "$URL/login.xhtml"
! grep -q "jsessionid=" "$TMP/p9.html"; resultado S9 "Sin jsessionid en las direcciones (URL)" $?

# S10 CSRF: POST a la API sin la cabecera de Ajax
c=$(curl -s -b "$TMP/j6" -o /dev/null -w '%{http_code}' -H 'Content-Type: application/json' \
    -d '{"ruc":"20999999992","razonSocial":"CSRF","contacto":"X","correo":"x@x.pe"}' "$URL/api/clientes")
[ "$c" = 403 ]; resultado S10 "API rechaza POST sin cabecera X-Requested-With (CSRF)" $?

# S11 XSS: un dato con <script> se muestra como texto
curl -s -b "$TMP/j6" -o /dev/null -H 'Content-Type: application/json' -H 'X-Requested-With: XMLHttpRequest' \
    -d '{"ruc":"20999999991","razonSocial":"<script>alert(1)</script> SAC","contacto":"Prueba","correo":"xss@prueba.pe"}' \
    "$URL/api/clientes"
curl -s -b "$TMP/j6" -o "$TMP/p11.html" "$URL/app/clientes.xhtml"
grep -q "&lt;script&gt;alert(1)&lt;/script&gt; SAC" "$TMP/p11.html" && ! grep -q "<script>alert(1)</script>" "$TMP/p11.html"
resultado S11 "XSS: el codigo HTML ingresado se muestra escapado" $?

# S12 Autorizacion: el vendedor no anula ni ve el diagnostico
login "$TMP/j12" ventas@autodev.pe ventas123
n=$(curl -s -b "$TMP/j12" "$URL/app/licencias.xhtml" | grep -c '>Anular<')
c=$(curl -s -b "$TMP/j12" -o /dev/null -w '%{http_code}' "$URL/app/diagnostico.jsp")
[ "$n" = 0 ] && [ "$c" = 403 ]; resultado S12 "Vendedor sin boton Anular y sin acceso al diagnostico (403)" $?

# S13 Errores sin detalle tecnico
curl -s -o "$TMP/p13.html" "$URL/no-existe.xhtml"
grep -q "Incidencia operativa" "$TMP/p13.html" && ! grep -qiE "exception|at [a-z]+\.[a-z]+\." "$TMP/p13.html"
resultado S13 "Pagina de error sin trazas tecnicas" $?

# S14 Claves guardadas con BCrypt (no en texto plano)
if command -v mysql >/dev/null 2>&1; then
    n=$(MYSQL_PWD="${MYSQL_PWD:-}" mysql -u "${MYSQL_USER:-root}" -N -e \
        "SELECT COUNT(*) FROM autodev_db.usuario WHERE clave NOT LIKE '\$2%' OR LENGTH(clave) <> 60" 2>/dev/null)
    [ "$n" = 0 ]; resultado S14 "Todas las claves en la base estan como resumen BCrypt" $?
fi

echo "-----------------------------------------------------------------"
echo "Resultado: $OK correctas, $FALLA con observaciones"
rm -rf "$TMP"
[ "$FALLA" -eq 0 ]
