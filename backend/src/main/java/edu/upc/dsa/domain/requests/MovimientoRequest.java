package edu.upc.dsa.domain.requests;

import io.swagger.annotations.ApiModel;

import javax.xml.bind.annotation.XmlRootElement;

/** Compra o devolución de un objeto de la tienda. */
@XmlRootElement
@ApiModel(value = "MovimientoRequest", description = "Compra o devolución de un objeto")
public class MovimientoRequest {
    private int jugadorId;
    private int objetoId;
    private int cantidad;

    public MovimientoRequest() {
    }

    public MovimientoRequest(int jugadorId, int objetoId, int cantidad) {
        this.jugadorId = jugadorId;
        this.objetoId = objetoId;
        this.cantidad = cantidad;
    }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    public int getObjetoId() { return objetoId; }
    public void setObjetoId(int objetoId) { this.objetoId = objetoId; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
