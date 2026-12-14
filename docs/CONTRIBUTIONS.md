# Reparto del trabajo

Cada integrante sube su parte con su propia cuenta de GitHub, así el commit queda a su nombre.

| Persona | Iteración 1 | Iteración 2 | Iteración 3 (niveles) |
|---|---|---|---|
| Marc Sans | Backend (Jersey + Grizzly + Swagger) | Web: estilo con CSS y validaciones de cliente | Android: mapa de niveles, ventajas que se gastan, dificultad, fondos y pantalla final |
| Eric | Tests del backend y documentación | ORM + MariaDB: DAO, conexión e insert del registro | Backend: todo en MariaDB con transacciones, niveles, progreso y monedas |
| Dani | Web: JavaScript común, inicio y ranking | Validaciones de servidor y despliegue a producción | Web: progreso y ranking por nivel · documentación · Unity con niveles |
| Marc Rubi | Web: registro y login | Web: páginas protegidas, cerrar sesión y tienda con ventajas | |
| Jose | Android: conexión con la API | Android: menú, sesión y botones de volver · inicio de Unity | |
| Gerard | Web: tienda y perfil | Android: tienda con ventajas y nuevo estilo de la partida | |

## Cómo subir un commit

1. En GitHub: **Add file → Upload files**.
2. Arrastrar el contenido de la carpeta del commit (respeta las carpetas `backend/`, `webapp/`, `android/`...).
3. Escribir el mensaje del commit y pulsar **Commit changes**.
4. Comprobar en **Actions** que Backend y Android salen en verde.
