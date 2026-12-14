package edu.upc.dsa.domain.requests;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.xml.bind.annotation.XmlRootElement;

/** Resultado de una partida que envía el juego. */
@XmlRootElement
@ApiModel(value = "PartidaRequest", description = "Resultado de una partida")
public class PartidaRequest {
    private int jugadorId;
    @ApiModelProperty(value = "Nivel jugado (1 = IO ... 5 = EA). Si no se envía, nivel 1", example = "1")
    private int nivel;
    private int puntuacion;
    private int duracionSegundos;
    @ApiModelProperty(value = "Objeto del inventario que se gasta en esta partida (0 = ninguno)", example = "0")
    private int objetoId;

    public PartidaRequest() {
    }

    public PartidaRequest(int jugadorId, int nivel, int puntuacion, int duracionSegundos) {
        this.jugadorId = jugadorId;
        this.nivel = nivel;
        this.puntuacion = puntuacion;
        this.duracionSegundos = duracionSegundos;
    }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    /** Las versiones anteriores del juego no envían el nivel: entonces es el 1. */
    public int getNivel() { return nivel == 0 ? 1 : nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }

    public int getPuntuacion() { return puntuacion; }
    public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }

    public int getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(int duracionSegundos) { this.duracionSegundos = duracionSegundos; }

    public int getObjetoId() { return objetoId; }
    public void setObjetoId(int objetoId) { this.objetoId = objetoId; }
}
