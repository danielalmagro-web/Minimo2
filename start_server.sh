#!/bin/bash
# Arranca Exam Rush (backend + web):
# compila con Maven y ejecuta Main con "mvn clean compile exec:java".
#   ./start_server.sh                       (puerto 8080)
#   SERVER_PORT=8081 ./start_server.sh      (otro puerto)
set -euo pipefail

cd "$(dirname "$0")/backend"
PORT="${SERVER_PORT:-8080}"

echo "=== Exam Rush Backend ==="
echo "Puerto: ${PORT}"

# Si el puerto ya está ocupado (por ejemplo, una instancia antigua nuestra), avisar
if command -v ss >/dev/null 2>&1; then
  if ss -tlnH 2>/dev/null | grep -q ":${PORT}\b"; then
    echo ""
    echo "ERROR: el puerto ${PORT} ya está en uso:"
    ss -tlnp 2>/dev/null | grep ":${PORT}\b" || true
    echo "Libera el puerto (kill <PID>) o arranca en otro: SERVER_PORT=8081 ./start_server.sh"
    exit 1
  fi
fi

export SERVER_PORT="${PORT}"
# Nombre con el que se entra desde fuera (lo usa Swagger). En la máquina de la asignatura (dsa4)
# se entra por http://dsa4.upc.edu (puerto 80, proxy de la UPC), no por el 8080.
if [ -z "${SERVER_PUBLIC_HOST:-}" ]; then
  case "$(hostname -s 2>/dev/null || hostname)" in
    dsa[0-9]*) SERVER_PUBLIC_HOST="$(hostname -s).upc.edu" ;;
    *)         SERVER_PUBLIC_HOST="localhost:${PORT}" ;;
  esac
fi
export SERVER_PUBLIC_HOST

# Base de datos MariaDB (si no está arrancada, la app funciona igual en memoria)
export DB_HOST="${DB_HOST:-127.0.0.1}"
export DB_PORT="${DB_PORT:-3306}"
export DB_NAME="${DB_NAME:-examrush}"
export DB_USER="${DB_USER:-examrush}"
export DB_PASS="${DB_PASS:-examrush}"

echo "Base de datos: ${DB_USER}@${DB_HOST}:${DB_PORT}/${DB_NAME}"
echo "Web: http://${SERVER_PUBLIC_HOST}/   Swagger: http://${SERVER_PUBLIC_HOST}/swagger/"
echo "Compilando y arrancando... (para parar: ENTER o Ctrl+C)"

mvn clean compile exec:java
