# Exam Rush en Unity

Juego de correr con scroll lateral para **Android** (y PC para probar), conectado a la misma API que la web y la app:
**5 niveles** (IO, PP, SO, DSA, EA), cada uno con su fondo, su recorrido fijo y su velocidad, estrellas, monedas
y ventajas de la tienda que se gastan.

## Cómo se juega

1. Al darle a Play sale el **mapa de niveles** con las estrellas de cada nivel (🔒 = bloqueado).
2. Al elegir un nivel se elige **una ventaja** del inventario (café +4 s, apuntes libros ×2 los primeros 4 s,
   cuaderno escudo contra una distracción), que se gasta.
3. El estudiante tiene **12 segundos** para recorrer el nivel hasta la bandera. Por el camino hay vallas, obstáculos
   altos, carteles colgados (hay que agacharse), plataformas y huecos (si caes, vuelves un poco atrás).
4. Encima de los obstáculos hay **libros** (suman nota) y **distracciones** (móviles, restan medio libro).
   Coger el 90 % de los libros de un recorrido es un 10.
5. Al llegar a la meta o acabarse el tiempo sale la **pantalla final**: nota, estrellas, monedas y botones de
   siguiente nivel, repetir o mapa.

### Controles

| Móvil (botones en pantalla) | Teclado (para probar en el PC) | Qué hace |
|---|---|---|
| ◄ (abajo a la izquierda) | ← o A | Atrás |
| ► (abajo a la izquierda) | → o D | Adelante |
| ▲ (abajo a la derecha) | Espacio, ↑ o W | Saltar (si lo mantienes, salta más alto) |
| ▼ (abajo a la derecha) | ↓ o S | Agacharse |

Se pueden pulsar varios botones a la vez (correr y saltar).

### Recorridos

Cada nivel es una línea de texto en `Assets/Scripts/Runner/Recorridos.cs` y siempre es el mismo. Por ejemplo, el nivel 1:

```
..L.L..v...LL..d...v.v..LLL..T..L._..ppp..v.
```

`L` libro · `D` distracción a media altura · `d` distracción en el suelo · `v` valla baja con libro ·
`A` obstáculo alto con libro · `T` cartel colgante (agacharse, libro debajo) · `p` / `q` plataforma con libro / distracción ·
`_` hueco · `.` nada. Para cambiar un nivel basta con cambiar su línea.

La dificultad sale del backend (`GET /niveles`): la **velocidad** del nivel hace correr más al estudiante (y separa
más las cosas) y los **puntos para un 10** fijan lo que vale cada libro. La nota la calcula el backend con `POST /partidas`.

## Scripts

| Script | Qué hace |
|---|---|
| `ApiClient.cs` | Llamadas a la API con `UnityWebRequest`: login, niveles, progreso, inventario y guardar partida |
| `ApiModels.cs` | Clases `[Serializable]` con los mismos campos que el JSON de la API |
| `GameManager.cs` | Tiempo, puntos, ventaja elegida, empezar y acabar el nivel y guardar el resultado (`POST /partidas`) |
| `PlayerController.cs` | El estudiante: correr, saltar, agacharse, caer por los huecos, recoger cosas y su dibujo animado |
| `PantallaNiveles.cs` | Mapa de niveles y elegir la ventaja antes de jugar |
| `PantallaResultado.cs` | Pantalla final con nota, estrellas y monedas |
| `Fondos.cs` | Decorado del fondo de cada nivel: ping pong, cafetería, biblioteca, pasillo y aula de examen |
| `Interfaz.cs` | Ayudas para crear la interfaz (canvas, textos y botones) desde código |
| `Runner/Recorridos.cs` | El mapa de texto de cada nivel |
| `Runner/Recorrido.cs` | Construye el nivel a partir del mapa: suelo, huecos, obstáculos, libros, distracciones y meta |
| `Runner/Controles.cs` | Botones táctiles y teclado |
| `Runner/BotonTactil.cs` | Botón que cuenta mientras se mantiene pulsado (multitáctil) |
| `Runner/Recogible.cs` | Libro o distracción del recorrido |
| `Runner/CamaraSeguir.cs` | La cámara sigue al estudiante de lado |
| `Runner/TextoFlotante.cs` | El "+12" / "-6" que aparece al coger algo |
| `Runner/Dibujo.cs` | Ayudas para dibujar con rectángulos de colores (hasta que haya sprites) |
| `PuenteAndroid.cs` | Dentro de la app de Android: recibe el jugador que ha iniciado sesión y vuelve a la app |
| `Editor/ExportarAndroid.cs` | Menú "Exam Rush > Exportar para la app de Android" (Unity as a Library) |

## Abrir el proyecto (Unity 6 o 2022 LTS)

1. Unity Hub → **Add → Add project from disk** → la carpeta `unity/` del repositorio.
2. Si sale el error `The type or namespace name 'Text' could not be found`: **Window → Package Manager → Unity Registry → uGUI → Install**.
3. Menú **Exam Rush → Montar escena** (lo hace `Assets/Editor/MontarEscena.cs`): crea `Assets/Scenes/Juego.unity` con todo
   y deja preparados los ajustes de Android.
4. Arrancar el backend (y MariaDB) y darle a **Play**.

En el PC, el `jugadorId` está puesto a mano en el inspector del GameManager (por defecto 1). Dentro de la app de
Android, el juego usa el jugador que ha iniciado sesión en la app (ver abajo).

## Dentro de la app de Android (Unity as a Library)

El juego va **dentro de la app de Android**: el botón **Jugar** de la app abre el juego de Unity con el jugador que ha
iniciado sesión, y en el mapa de niveles sale **Volver a la app**.

1. En Unity Hub, instalar el módulo **Android Build Support** (con OpenJDK y Android SDK & NDK) para tu versión de Unity.
2. Menú **Exam Rush → Exportar para la app de Android** (`Assets/Editor/ExportarAndroid.cs`). Configura el build
   (IL2CPP, ARM64 para el móvil y x86_64 para el emulador, minSdk 24) y exporta el juego en
   `unity/Builds/AndroidLibrary/`. Esta carpeta **no se sube a GitHub** (ocupa mucho): cada uno la genera en su ordenador.
3. Abrir `android/` en Android Studio: `settings.gradle` encuentra el módulo `unityLibrary` y lo mete en la app.
   **Sync** y ▶ (emulador o móvil).
4. Cada vez que se cambie algo en Unity, repetir el paso 2 y volver a compilar la app.

Si no se ha exportado, la app se compila igual, sin el juego de Unity, y Jugar abre el mapa de niveles hecho en Android
(así GitHub Actions compila la app sin necesitar Unity).

Cómo se comunican: la app abre `com.unity3d.player.UnityPlayerActivity` (en su propio proceso, `:unity`) con el extra
`jugadorId`; en Unity lo lee `PuenteAndroid.cs`, y "Volver a la app" cierra esa pantalla.

## Jugar en el móvil como app aparte (Android)

1. En Unity Hub, instalar el módulo **Android Build Support** (con OpenJDK y Android SDK & NDK) para tu versión de Unity.
2. **File → Build Profiles → Android → Switch Platform**.
3. **Exam Rush → Preparar Android** (ya lo hace Montar escena): pantalla en horizontal, HTTP permitido
   (el backend no tiene https) y paquete `edu.upc.dsa.examrush`.
4. En el móvil `localhost` es el propio móvil, así que el **ApiClient** usa **Url Movil**, que por defecto es el
   servidor de la asignatura: `http://dsa4.upc.edu/dsaApp/` (puerto 80, a través del proxy de la UPC).
   Para probar con el backend de tu ordenador, cambia Url Movil por su IP en la misma wifi (en Windows sale con
   `ipconfig`), por ejemplo `http://192.168.1.35:8080/dsaApp/`, y permite el puerto 8080 en el firewall de Windows.
5. Con el móvil conectado por USB y la depuración USB activada: **Build And Run**. O **Build** para sacar el `.apk`
   e instalarlo a mano.
