package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.orm.Session;

import java.util.List;

/** Acceso al inventario (qué objetos tiene cada jugador) en MariaDB. */
public interface IInventarioDAO {
    List<Inventario> getInventarioByJugador(int jugadorId);

    // Dentro de una transacción (comprar, devolver, gastar un objeto en una partida)
    Inventario getInventario(Session session, int jugadorId, int objetoId);
    void addInventario(Session session, Inventario inventario);
    void updateInventario(Session session, Inventario inventario);
    void deleteInventario(Session session, Inventario inventario);

    void clear();
}
