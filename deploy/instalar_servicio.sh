#!/bin/bash
# Deja Exam Rush siempre encendido en la máquina de producción: arranca solo al encender la máquina,
# no se para al cerrar el SSH y, si se cae, vuelve a arrancar.
#
#   Uso (en la máquina, desde la carpeta del repositorio):   sudo bash deploy/instalar_servicio.sh
#
# Después:
#   sudo systemctl status examrush        ¿está en marcha?
#   sudo journalctl -u examrush -f        ver los logs (Ctrl+C para salir)
#   sudo systemctl restart examrush       reiniciar (por ejemplo después de actualizar)
#   sudo systemctl stop examrush          parar
set -euo pipefail

if [ "$(id -u)" -ne 0 ]; then
  echo "Hay que ejecutarlo con sudo:  sudo bash deploy/instalar_servicio.sh"
  exit 1
fi

REPO="$(cd "$(dirname "$0")/.." && pwd)"
USUARIO="${SUDO_USER:-root}"
PORT="${SERVER_PORT:-8080}"

# Si el servidor ya está arrancado a mano (./start_server.sh), el servicio no podrá usar el puerto
if command -v ss >/dev/null 2>&1 && ss -tlnH 2>/dev/null | grep -q ":${PORT}\b"; then
  echo "El puerto ${PORT} ya está en uso (seguramente el servidor arrancado a mano):"
  ss -tlnp 2>/dev/null | grep ":${PORT}\b" || true
  echo "Páralo primero (ENTER o Ctrl+C en su terminal, o kill <PID>) y vuelve a ejecutar este script."
  exit 1
fi

sed -e "s#@REPO@#${REPO}#g" -e "s#@USUARIO@#${USUARIO}#g" "${REPO}/deploy/examrush.service" \
  > /etc/systemd/system/examrush.service

systemctl daemon-reload
systemctl enable --now examrush
echo ""
echo "Servicio instalado (usuario ${USUARIO}, carpeta ${REPO}). La primera vez tarda un poco en compilar."
echo "Logs: sudo journalctl -u examrush -f"
systemctl --no-pager status examrush || true
