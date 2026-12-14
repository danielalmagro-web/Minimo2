package edu.upc.dsa.domain.to;

/** Una fila del ranking. */
public class RankingTO {
    private int puesto;
    private String nombre;
    private int puntuacion;
    private int nivel;

    public RankingTO() {
    }

    public RankingTO(int puesto, String nombre, int puntuacion, int nivel) {
        this.puesto = puesto;
        this.nombre = nombre;
        this.puntuacion = puntuacion;
        this.nivel = nivel;
    }

    public int getPuesto() { return puesto; }
    public void setPuesto(int puesto) { this.puesto = puesto; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getPuntuacion() { return puntuacion; }
    public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }

    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
}
