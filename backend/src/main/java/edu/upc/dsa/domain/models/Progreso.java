package edu.upc.dsa.domain.models;

/**
 * Mejor resultado de un jugador en un nivel (tabla Progreso, una fila por jugador y nivel).
 * Si la mejor nota llega a la nota mínima del nivel, se desbloquea el siguiente.
 */
public class Progreso {
    private int id;
    private int jugadorId;
    private int nivel;
    private double mejorNota;
    private int estrellas;

    public Progreso() {
    }

    public Progreso(int jugadorId, int nivel, double mejorNota, int estrellas) {
        this.jugadorId = jugadorId;
        this.nivel = nivel;
        this.mejorNota = mejorNota;
        this.estrellas = estrellas;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }

    public double getMejorNota() { return mejorNota; }
    public void setMejorNota(double mejorNota) { this.mejorNota = mejorNota; }

    public int getEstrellas() { return estrellas; }
    public void setEstrellas(int estrellas) { this.estrellas = estrellas; }

    @Override
    public String toString() {
        return "Progreso [jugadorId=" + jugadorId + ", nivel=" + nivel + ", mejorNota=" + mejorNota + ", estrellas=" + estrellas + "]";
    }
}
