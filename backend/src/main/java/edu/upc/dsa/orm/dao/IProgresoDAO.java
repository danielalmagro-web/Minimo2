package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Progreso;
import edu.upc.dsa.orm.Session;

import java.util.List;

/** Acceso al progreso de cada jugador en cada nivel (tabla Progreso). */
public interface IProgresoDAO {
    List<Progreso> getProgresoByJugador(int jugadorId);

    // Dentro de una transacción (al guardar una partida)
    Progreso getProgreso(Session session, int jugadorId, int nivel);
    void addProgreso(Session session, Progreso progreso);
    void updateProgreso(Session session, Progreso progreso);

    void clear();
}
