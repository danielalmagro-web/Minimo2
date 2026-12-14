# Despliegue a producción

Objetivo de la iteración 2: además de en nuestro PC, enseñar una pequeña demo funcionando en
**otra máquina** (la de producción de la asignatura): en el servidor se clona el repo y se arranca
con Maven (`mvn clean compile exec:java`).

## Qué se ha preparado

| Fichero | Para qué |
|---|---|
| `start_server.sh` / `start_server.bat` | Comprueba que el puerto está libre, pone la configuración y ejecuta `mvn clean compile exec:java` |
| `Main.java` | Escucha en `0.0.0.0` (acepta conexiones de otros ordenadores). Puerto con `SERVER_PORT` y nombre público con `SERVER_PUBLIC_HOST`. Si el puerto está ocupado lo dice claramente |
| `services/CorsFilter.java` | Cabeceras CORS para que Unity u otras webs puedan llamar a la API |
| `backend/pom.xml` | `exec-maven-plugin` 3.1.0 y `slf4j-log4j12` |
| `db/DBUtils.java` | Datos de MariaDB por variables de entorno (`DB_HOST`, `DB_USER`, `DB_PASS`...) con timeouts |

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

Abrir desde otro ordenador: `http://dsaX.upc.edu:8080/` (web) y `http://dsaX.upc.edu:8080/swagger/`.

Si el puerto 8080 lo usa otro grupo: `SERVER_PORT=8081 ./start_server.sh`.

Para que siga funcionando al cerrar la sesión SSH:

```bash
nohup ./start_server.sh > server.log 2>&1 &     # ver logs: tail -f server.log
kill <PID>                                     # pararlo (el PID sale con: ss -tlnp | grep 8080)
```

Actualizar después de un push: parar, `git pull`, volver a ejecutar `sudo mariadb < backend/db/schema.sql`
(crea las tablas o columnas nuevas sin borrar datos) y `./start_server.sh`.

Si MariaDB de producción tiene otro usuario o contraseña: `DB_USER=... DB_PASS=... ./start_server.sh`.

## Android contra producción

`android/.../ApiClient.java` ya apunta a `http://dsa4.upc.edu/dsaApp/` y Unity usa la misma dirección en el móvil
(`urlMovil` en `ApiClient.cs`). Como es `http` (sin certificado), el `AndroidManifest.xml` lleva
`android:usesCleartextTraffic="true"`. Para probar contra el backend del ordenador desde el emulador,
poner `http://10.0.2.2:8080/dsaApp/`.
