package edu.upc.dsa.domain.models;

/**
 * Relación jugador-objeto: cuántas unidades de un objeto tiene un jugador.
 * En la base de datos es la tabla Inventario (una fila por jugador y objeto).
 */
public class Inventario {
    private int id;
    private int jugadorId;
    private int objetoId;
    private String nombreObjeto;
    private int cantidad;

    public Inventario() {
    }

    public Inventario(int jugadorId, int objetoId, String nombreObjeto, int cantidad) {
        this.jugadorId = jugadorId;
        this.objetoId = objetoId;
        this.nombreObjeto = nombreObjeto;
        this.cantidad = cantidad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    public int getObjetoId() { return objetoId; }
    public void setObjetoId(int objetoId) { this.objetoId = objetoId; }

    public String getNombreObjeto() { return nombreObjeto; }
    public void setNombreObjeto(String nombreObjeto) { this.nombreObjeto = nombreObjeto; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    @Override
    public String toString() {
        return "Inventario [jugadorId=" + jugadorId + ", objeto=" + nombreObjeto + ", cantidad=" + cantidad + "]";
    }
}
