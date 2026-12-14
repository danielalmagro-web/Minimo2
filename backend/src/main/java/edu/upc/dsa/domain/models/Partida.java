package edu.upc.dsa.domain.models;

/**
 * Resultado de una partida jugada por un jugador en un nivel.
 */
public class Partida {
    private int id;
    private int jugadorId;
    private int nivel;
    private int puntuacion;
    private int duracionSegundos;
    private double notaExamen;
    private int estrellas;
    private int monedas;
    private String fecha;

    public Partida() {
    }

    public Partida(int id, int jugadorId, int nivel, int puntuacion, int duracionSegundos,
                   double notaExamen, int estrellas, String fecha) {
        this.id = id;
        this.jugadorId = jugadorId;
        this.nivel = nivel;
        this.puntuacion = puntuacion;
        this.duracionSegundos = duracionSegundos;
        this.notaExamen = notaExamen;
        this.estrellas = estrellas;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }

    public int getPuntuacion() { return puntuacion; }
    public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }

    public int getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(int duracionSegundos) { this.duracionSegundos = duracionSegundos; }

    public double getNotaExamen() { return notaExamen; }
    public void setNotaExamen(double notaExamen) { this.notaExamen = notaExamen; }

    public int getEstrellas() { return estrellas; }
    public void setEstrellas(int estrellas) { this.estrellas = estrellas; }

    public int getMonedas() { return monedas; }
    public void setMonedas(int monedas) { this.monedas = monedas; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    @Override
    public String toString() {
        return "Partida [id=" + id + ", jugadorId=" + jugadorId + ", nivel=" + nivel + ", puntuacion=" + puntuacion
                + ", nota=" + notaExamen + ", estrellas=" + estrellas + "]";
    }
}
