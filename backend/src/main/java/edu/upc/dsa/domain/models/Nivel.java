package edu.upc.dsa.domain.models;

/**
 * Un nivel del juego = un examen de una asignatura, con su escenario y su dificultad.
 * Android y Unity leen esta configuración de la API (GET /niveles), así la dificultad
 * se cambia en un solo sitio.
 */
public class Nivel {
    private int numero;               // 1..5
    private String codigo;            // IO, PP, SO, DSA, EA
    private String nombre;            // "Examen de IO"
    private String escenario;         // dónde se juega: fondo del nivel
    private int puntosParaDiez;       // puntos que hacen falta para sacar un 10
    private int duracionSegundos;     // lo que dura el examen
    private int probDistraccion;      // % de lo que cae que son distracciones
    private double itemsPorSegundo;   // cuántas cosas caen por segundo
    private double velocidad;         // multiplicador de la velocidad de caída (al inicio de la partida)
    private double notaMinima;        // nota para aprobar y desbloquear el siguiente nivel

    public Nivel() {
    }

    public Nivel(int numero, String codigo, String escenario, int puntosParaDiez, int duracionSegundos,
                 int probDistraccion, double itemsPorSegundo, double velocidad, double notaMinima) {
        this.numero = numero;
        this.codigo = codigo;
        this.nombre = "Examen de " + codigo;
        this.escenario = escenario;
        this.puntosParaDiez = puntosParaDiez;
        this.duracionSegundos = duracionSegundos;
        this.probDistraccion = probDistraccion;
        this.itemsPorSegundo = itemsPorSegundo;
        this.velocidad = velocidad;
        this.notaMinima = notaMinima;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEscenario() { return escenario; }
    public void setEscenario(String escenario) { this.escenario = escenario; }

    public int getPuntosParaDiez() { return puntosParaDiez; }
    public void setPuntosParaDiez(int puntosParaDiez) { this.puntosParaDiez = puntosParaDiez; }

    public int getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(int duracionSegundos) { this.duracionSegundos = duracionSegundos; }

    public int getProbDistraccion() { return probDistraccion; }
    public void setProbDistraccion(int probDistraccion) { this.probDistraccion = probDistraccion; }

    public double getItemsPorSegundo() { return itemsPorSegundo; }
    public void setItemsPorSegundo(double itemsPorSegundo) { this.itemsPorSegundo = itemsPorSegundo; }

    public double getVelocidad() { return velocidad; }
    public void setVelocidad(double velocidad) { this.velocidad = velocidad; }

    public double getNotaMinima() { return notaMinima; }
    public void setNotaMinima(double notaMinima) { this.notaMinima = notaMinima; }

    @Override
    public String toString() {
        return "Nivel [" + numero + " " + codigo + ", " + escenario + ", 10 = " + puntosParaDiez + " puntos]";
    }
}
