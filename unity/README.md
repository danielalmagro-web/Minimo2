# Exam Rush en Unity

Misma partida que en Android y conectada a la misma API: **5 niveles** (IO, PP, SO, DSA, EA),
cada uno con su fondo y su dificultad, estrellas, monedas y ventajas de la tienda que se gastan.

## Cómo se juega

1. Al darle a Play sale el **mapa de niveles** con las estrellas de cada nivel (🔒 = bloqueado).
2. Al elegir un nivel se elige **una ventaja** del inventario (café +10 s, apuntes libros ×2, cuaderno escudo), que se gasta.
3. Libros +10, distracciones −5. Cada nivel dura menos, caen más cosas y más rápido, y dentro de la partida todo acelera.
4. Al acabar sale la **pantalla final**: nota, estrellas, monedas y botones de siguiente nivel, repetir o mapa.

La dificultad no está en Unity: se lee del backend (`GET /niveles`), igual que en Android.

## Scripts (`Assets/Scripts/`)

| Script | Qué hace |
|---|---|
| `ApiClient.cs` | Llamadas a la API con `UnityWebRequest`: login, niveles, progreso, inventario y guardar partida |
| `ApiModels.cs` | Clases `[Serializable]` con los mismos campos que el JSON de la API |
| `GameManager.cs` | Tiempo, puntos, ventaja elegida, velocidad que sube y guardar el resultado (`POST /partidas`) |
| `PantallaNiveles.cs` | Mapa de niveles y elegir la ventaja antes de jugar |
| `PantallaResultado.cs` | Pantalla final con nota, estrellas y monedas |
| `Fondos.cs` | Fondo de cada nivel: ping pong, cafetería, biblioteca, pasillo y aula de examen |
| `Interfaz.cs` | Ayudas para crear la interfaz (canvas, textos y botones) desde código |
| `PlayerController.cs` | Movimiento del estudiante y choque con lo que cae |
| `FallingItem.cs` | Libro o distracción que cae (más rápido según el nivel) |
| `Spawner.cs` | Crea libros y distracciones según el nivel |

## Abrir el proyecto (Unity 6 o 2022 LTS)

1. Unity Hub → **Add → Add project from disk** → la carpeta `unity/` del repositorio.
2. Si sale el error `The type or namespace name 'Text' could not be found`: **Window → Package Manager → Unity Registry → uGUI → Install**.
3. Menú **Exam Rush → Montar escena** (lo hace `Assets/Editor/MontarEscena.cs`): crea `Assets/Scenes/Juego.unity` con todo.
4. Arrancar el backend (y MariaDB) y darle a **Play**.

El `jugadorId` está puesto a mano en el inspector del GameManager (por defecto 1); `ApiClient.Login` ya está
preparado para hacer el login desde Unity.
