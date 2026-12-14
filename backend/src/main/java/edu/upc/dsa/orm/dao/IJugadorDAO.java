package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.orm.Session;

import java.util.List;

/** Acceso a los jugadores guardados en MariaDB. */
public interface IJugadorDAO {
    int addJugador(String nombre, String email, String passwordHash);
    Jugador getJugador(int jugadorId);
    Jugador getJugadorByEmail(String email);
    List<Jugador> getJugadores();
    void updateSaldo(int jugadorId, double saldo);
    void deleteJugador(int jugadorId);

    // Dentro de una transacción (la sesión la abre y la cierra el gestor)
    Jugador getJugador(Session session, int jugadorId);
    void updateJugador(Session session, Jugador jugador);

    void clear();
}
