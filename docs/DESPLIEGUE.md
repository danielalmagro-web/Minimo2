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
ssh usuario@dsaX.upc.edu                       # la máquina de producción del grupo
git clone https://github.com/tucantas/ExamRush.git
cd ExamRush
sudo mariadb < backend/db/schema.sql           # base de datos: hace falta, todos los datos se guardan en MariaDB
./start_server.sh                              # parar con ENTER o Ctrl+C
```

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

En `android/.../ApiClient.java` cambiar `BASE_URL` por `http://dsaX.upc.edu:8080/dsaApp/`.
Si el servidor es `http` (sin certificado), Android necesita `android:usesCleartextTraffic="true"`
en el `AndroidManifest.xml`.
