# Despliegue a producción

El backend y la web están en la máquina de producción del grupo (**dsa4**): en el servidor se clona el repo
y se arranca con Maven (`mvn clean compile exec:java`), como servicio para que esté siempre encendido.
La app de Android (con el juego de Unity dentro) se conecta a `http://dsa4.upc.edu/dsaApp/`.

## Qué se ha preparado

| Fichero | Para qué |
|---|---|
| `start_server.sh` / `start_server.bat` | Comprueba que el puerto está libre, pone la configuración y ejecuta `mvn clean compile exec:java` |
| `Main.java` | Escucha en `0.0.0.0` (acepta conexiones de otros ordenadores). Puerto con `SERVER_PORT` y nombre público con `SERVER_PUBLIC_HOST`. Si el puerto está ocupado lo dice claramente |
| `services/CorsFilter.java` | Cabeceras CORS para que Unity u otras webs puedan llamar a la API |
| `backend/pom.xml` | `exec-maven-plugin` 3.1.0 y `slf4j-log4j12` |
| `db/DBUtils.java` | Datos de MariaDB por variables de entorno (`DB_HOST`, `DB_USER`, `DB_PASS`...) con timeouts |
| `deploy/examrush.service` + `deploy/instalar_servicio.sh` | Servicio de systemd: el servidor siempre encendido en dsa4 |
| `deploy/actualizar.sh` | Actualizar producción: `git pull`, `schema.sql` y reiniciar el servicio |

## En local

```bash
./start_server.sh            # Linux/Mac
start_server.bat             # Windows
```

## En la máquina de producción

```bash
ssh dsa@10.4.120.126                           # IP flotante de dsa4 (con la VPN UPClink si estás fuera de la UPC)
git clone https://github.com/tucantas/ExamRush.git
cd ExamRush
sudo mariadb < backend/db/schema.sql           # base de datos: hace falta, todos los datos se guardan en MariaDB
./start_server.sh                              # parar con ENTER o Ctrl+C
```

Direcciones de la máquina del grupo (dsa4):

| Dirección | Qué es | Para qué |
|---|---|---|
| `192.168.10.214` | IP privada de la máquina | El backend escucha ahí en el puerto 8080 (`Main` escucha en `0.0.0.0`) |
| `10.4.120.126` | IP flotante, solo dentro de la red de la UPC (o con la VPN) | Entrar por SSH (`dsa@10.4.120.126`) |
| `dsa4.upc.edu` | Nombre público, detrás del proxy de la UPC | Web, Swagger, Android y Unity: `http://dsa4.upc.edu/` (puerto 80) |

Camino de una petición: móvil → `http://dsa4.upc.edu` → proxy de la UPC → `192.168.10.214:8080`.
En dsa4, `start_server.sh` pone solo `SERVER_PUBLIC_HOST=dsa4.upc.edu` para que Swagger llame al puerto 80.

Abrir desde otro ordenador o desde el móvil: `http://dsa4.upc.edu/` (web) y `http://dsa4.upc.edu/swagger/`.
Desde fuera el 8080 está cerrado: siempre se entra por el puerto 80 del proxy.

Si el puerto 8080 lo usa otra cosa: `SERVER_PORT=8081 ./start_server.sh` (y avisar al profesor para que cambie la regla del proxy).

## Dejarlo siempre encendido (servicio)

Arrancado a mano, el servidor se para al cerrar la sesión SSH o al reiniciar la máquina.
Para que esté siempre en marcha se instala como servicio de `systemd` (`deploy/examrush.service`):

```bash
cd ~/ExamRush
sudo bash deploy/instalar_servicio.sh     # una sola vez (antes, parar el servidor si está arrancado a mano)
```

| Para | Comando |
|---|---|
| Ver si está en marcha | `sudo systemctl status examrush` |
| Ver los logs | `sudo journalctl -u examrush -f` (Ctrl+C para salir) |
| Reiniciar | `sudo systemctl restart examrush` |
| Parar | `sudo systemctl stop examrush` |

El servicio arranca solo al encender la máquina (después de MariaDB) y, si se cae, vuelve a arrancar a los 10 segundos.

## Actualizar después de un push

```bash
cd ~/ExamRush
bash deploy/actualizar.sh     # git pull + schema.sql (sin borrar datos) + reiniciar el servicio
```

Si MariaDB de producción tiene otro usuario o contraseña: `DB_USER=... DB_PASS=... ./start_server.sh`.

## Android y Unity contra producción

`android/.../ApiClient.java` ya apunta a `http://dsa4.upc.edu/dsaApp/` y Unity usa la misma dirección en el móvil
(`urlMovil` en `ApiClient.cs`). Como es `http` (sin certificado), el `AndroidManifest.xml` lleva
`android:usesCleartextTraffic="true"`. Para probar contra el backend del ordenador desde el emulador,
poner `http://10.0.2.2:8080/dsaApp/`.
