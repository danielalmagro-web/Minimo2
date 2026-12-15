#!/bin/bash
# Actualiza el servidor de producción con lo último de GitHub:
# baja los cambios, aplica schema.sql (tablas o columnas nuevas, sin borrar datos) y reinicia el servicio.
#
#   Uso (en la máquina, desde la carpeta del repositorio):   bash deploy/actualizar.sh
set -euo pipefail

REPO="$(cd "$(dirname "$0")/.." && pwd)"
cd "${REPO}"

git pull
sudo mariadb < backend/db/schema.sql
sudo systemctl restart examrush
echo "Actualizado. Logs: sudo journalctl -u examrush -f"
