package edu.upc.dsa.domain.to;

import java.util.ArrayList;
import java.util.List;

/** Mapa de niveles de un jugador: GET /jugadores/{id}/progreso */
public class ProgresoTO {
    private int jugadorId;
    private int nivelMaximo;          // el nivel más alto que puede jugar
    private int estrellasTotales;     // de 0 a 15
    private List<NivelProgresoTO> niveles = new ArrayList<>();

    public ProgresoTO() {
    }

    public ProgresoTO(int jugadorId) {
        this.jugadorId = jugadorId;
    }

    public int getJugadorId() { return jugadorId; }
    public void setJugadorId(int jugadorId) { this.jugadorId = jugadorId; }

    public int getNivelMaximo() { return nivelMaximo; }
    public void setNivelMaximo(int nivelMaximo) { this.nivelMaximo = nivelMaximo; }

    public int getEstrellasTotales() { return estrellasTotales; }
    public void setEstrellasTotales(int estrellasTotales) { this.estrellasTotales = estrellasTotales; }

    public List<NivelProgresoTO> getNiveles() { return niveles; }
    public void setNiveles(List<NivelProgresoTO> niveles) { this.niveles = niveles; }
}
