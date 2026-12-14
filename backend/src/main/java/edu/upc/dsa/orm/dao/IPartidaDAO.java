package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.orm.Session;

import java.util.List;

/** Acceso a las partidas jugadas guardadas en MariaDB. */
public interface IPartidaDAO {
    List<Partida> getPartidasByJugador(int jugadorId);
    List<Partida> getPartidas();

    // Dentro de una transacción
    void addPartida(Session session, Partida partida);

    void clear();
}
