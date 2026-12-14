# Contrato de la API

Servidor: `http://localhost:8080` · Swagger UI: <http://localhost:8080/swagger/>

## Rutas (base `/dsaApp`)

| Método y ruta | Uso | Éxito |
|---|---|---|
| `POST /usuarios/registro` | `{nombre, email, password, password2}` (las dos contraseñas deben coincidir) | 201 |
| `POST /usuarios/login` | `{email, password}` | 200 |
| `GET /tienda/objetos` | Catálogo | 200 |
| `POST /tienda/compras` | `{jugadorId, objetoId, cantidad}` | 200 |
| `POST /tienda/devoluciones` | `{jugadorId, objetoId, cantidad}` | 200 |
| `GET /jugadores/{id}` | Perfil y saldo | 200 |
| `GET /jugadores/{id}/inventario` | Inventario | 200 |
| `GET /jugadores/{id}/partidas` | Últimas 10 partidas | 200 |
| `GET /jugadores/{id}/progreso` | Mapa de niveles: mejor nota, estrellas y desbloqueado de cada nivel | 200 |
| `GET /niveles` · `GET /niveles/{n}` | Los 5 niveles y su dificultad | 200 |
| `POST /partidas` | `{jugadorId, nivel, puntuacion, duracionSegundos, objetoId}` | 201 |
| `GET /ranking?limite=10&nivel=0` | Mejores puntuaciones (nivel 0 = todos) | 200 |

Errores: `400` datos incorrectos · `401` login incorrecto · `404` no existe · `409` email repetido,
saldo/existencias insuficientes, devolución no permitida, nivel bloqueado o no tener el objeto elegido.
Formato: `{"status":409,"mensaje":"..."}`.

## POST /partidas

```json
{"jugadorId": 1, "nivel": 2, "puntuacion": 320, "duracionSegundos": 43, "objetoId": 2}
```

- `nivel`: 1 = IO, 2 = PP, 3 = SO, 4 = DSA, 5 = EA. Si no se envía, es el 1 (versiones anteriores del juego).
- `objetoId`: ventaja elegida antes del nivel; se gasta una unidad del inventario. `0` o sin enviar = ninguna.
- Respuesta: la partida con `notaExamen`, `estrellas` y `monedas` (ya sumadas al saldo).

## Reglas

- Cada jugador empieza con 100 monedas de saldo.
- Nota = puntuación / puntos del 10 del nivel × 10 (máximo 10, un decimal). IO 300 · PP 400 · SO 500 · DSA 650 · EA 800.
- Estrellas: ★ con un 5 · ★★ con un 7 · ★★★ con un 9.
- El nivel 1 está siempre abierto; los demás se desbloquean aprobando el anterior (EA pide un 6, el resto un 5).
- Monedas al acabar: nota × (nivel + 2). IO con un 10 → 30 · EA con un 10 → 70.
