using System;

// Mismos campos que el JSON de la API del backend.
// JsonUtility de Unity necesita [Serializable] y atributos públicos con el mismo nombre.
[Serializable] public class LoginRequest { public string email; public string password; }
[Serializable] public class Jugador { public int id; public string nombre; public string email; public double saldo; }
[Serializable] public class Inventario { public int jugadorId; public int objetoId; public string nombreObjeto; public int cantidad; }
[Serializable] public class ErrorApi { public int status; public string mensaje; }

// Partida jugada en un nivel. objetoId = ventaja elegida antes del nivel (se gasta), 0 = ninguna
[Serializable] public class PartidaRequest { public int jugadorId; public int nivel; public int puntuacion; public int duracionSegundos; public int objetoId; }
[Serializable] public class Partida { public int id; public int jugadorId; public int nivel; public int puntuacion; public double notaExamen; public int estrellas; public int monedas; public string fecha; }

// Niveles (GET /niveles): una asignatura por nivel con su escenario y su dificultad
[Serializable] public class Nivel
{
    public int numero; public string codigo; public string nombre; public string escenario;
    public int puntosParaDiez; public int duracionSegundos; public int probDistraccion;
    public double itemsPorSegundo; public double velocidad; public double notaMinima;
}

// Mapa de niveles del jugador (GET /jugadores/{id}/progreso)
[Serializable] public class NivelProgreso { public int numero; public string codigo; public string nombre; public string escenario; public double mejorNota; public int estrellas; public bool aprobado; public bool desbloqueado; }
[Serializable] public class Progreso { public int jugadorId; public int nivelMaximo; public int estrellasTotales; public NivelProgreso[] niveles; }

// JsonUtility no lee arrays sueltos: se envuelven en {"items": [...]}
[Serializable] public class ListaInventario { public Inventario[] items; }
[Serializable] public class ListaNiveles { public Nivel[] items; }
