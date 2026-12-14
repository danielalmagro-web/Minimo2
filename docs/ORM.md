# ORM y base de datos (MariaDB)

Desde la iteración 3 **todos los datos se guardan en MariaDB**: jugadores, objetos de la tienda, inventario y partidas.
El gestor (`ExamRushManagerImpl`, Singleton) ya no tiene listas en memoria: todo pasa por los DAO del ORM.
Si se reinicia el servidor no se pierde nada.

## Piezas

| Clase | Qué hace |
|---|---|
| `db/DBUtils` | Datos de conexión (variables de entorno `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS`) y `getConnection()` con timeouts |
| `orm/FactorySession` | Abre una `Session` con una conexión JDBC nueva |
| `orm/Session`, `orm/SessionImpl` | CRUD genérico (`save`, `get`, `update`, `delete`, `findAll`, `query`, `deleteAll`) y transacciones (`beginTransaction`, `commit`, `rollback`) |
| `orm/util/QueryHelper` | Construye el SQL a partir de la clase (tabla = clase, columnas = atributos) |
| `orm/util/ObjectHelper` | Reflexión: lista atributos y llama a getters/setters de cualquier objeto |
| `orm/dao/*DAO`, `orm/dao/*DAOImpl` | Un DAO por tabla: `Jugador`, `Objeto`, `Inventario`, `Partida` |
| `orm/dao/OrmDemo` | `main` para enseñar la conexión y el insert |

## Transacciones

Comprar y devolver cambian tres tablas (saldo del jugador, existencias del objeto e inventario).
Se hace todo dentro de una transacción:

```java
session = FactorySession.openSession();
session.beginTransaction();
...                       // updates y inserts con la misma sesión
session.commit();         // si algo falla -> session.rollback() y no se guarda nada
```

## Ponerlo en marcha en local

```bash
sudo apt install mariadb-server        # Windows/Mac: instalador de mariadb.org
sudo mariadb < backend/db/schema.sql   # crea las BD examrush y examrush_test, el usuario examrush/examrush y las tablas
```

En Windows con HeidiSQL: abrir `backend/db/schema.sql` y ejecutarlo (▶). Se puede volver a ejecutar sin perder datos.

## Tests

- `mvn test` usa la base de datos **examrush_test** (está en el `pom.xml`), así los tests pueden vaciarla sin tocar los datos de verdad.
- Sin MariaDB los tests que la necesitan salen como *skipped*.
- En GitHub Actions el workflow `backend.yml` arranca un MariaDB, ejecuta `schema.sql` y pasa todos los tests.
