package es.examrush.android;

import java.util.List;

public final class ApiModels {
    private ApiModels() {}
    // El backend pide la contraseña dos veces (password y password2) y comprueba que coinciden
    public static class Registro { public String nombre, email, password, password2; public Registro(String n,String e,String p,String p2){nombre=n;email=e;password=p;password2=p2;} }
    public static class Login { public String email, password; public Login(String e,String p){email=e;password=p;} }
    public static class Movimiento { public long jugadorId, objetoId; public int cantidad; public Movimiento(long j,long o,int c){jugadorId=j;objetoId=o;cantidad=c;} }
    // Partida jugada en un nivel (1 = IO ... 5 = EA); el backend exige la duración (1-300 s).
    // objetoId: la ventaja elegida antes del nivel, que se gasta del inventario (0 = ninguna)
    public static class PartidaRequest { public long jugadorId, objetoId; public int nivel, puntuacion, duracionSegundos; public PartidaRequest(long j,int n,int p,int d,long o){jugadorId=j;nivel=n;puntuacion=p;duracionSegundos=d;objetoId=o;} }
    public static class Jugador { public long id; public String nombre,email; public double saldo; }
    // Los objetos no dan puntos: cada uno da una ventaja en la partida (campo "ventaja" del backend)
    public static class Objeto { public long id; public String nombre,descripcion,ventaja; public double precio; public int existencias; public String toString(){return nombre+" · "+precio+" puntos · stock "+existencias;} }
    public static class Inventario { public long jugadorId,objetoId; public String nombreObjeto; public int cantidad; public String toString(){return nombreObjeto+" · "+cantidad;} }
    public static class Mensaje { public String mensaje; public Jugador jugador; public Inventario inventario; }
    public static class Partida { public long id,jugadorId; public int nivel,puntuacion,estrellas,monedas; public double notaExamen; public String fecha; }
    // Niveles: una asignatura por nivel, con su escenario y su dificultad (GET /niveles)
    public static class Nivel { public int numero,puntosParaDiez,duracionSegundos,probDistraccion; public String codigo,nombre,escenario; public double itemsPorSegundo,velocidad,notaMinima; }
    // Mapa de niveles del jugador (GET /jugadores/{id}/progreso)
    public static class NivelProgreso { public int numero,estrellas; public String codigo,nombre,escenario; public double mejorNota; public boolean aprobado,desbloqueado; }
    public static class Progreso { public long jugadorId; public int nivelMaximo,estrellasTotales; public List<NivelProgreso> niveles; }
    public static class Ranking { public int puesto; public String nombre; public int puntuacion; }
    // Errores del backend: {"status": 409, "mensaje": "..."}
    public static class Error { public int status; public String mensaje; }
}
