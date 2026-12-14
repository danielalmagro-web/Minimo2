package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** DAO de Partida. */
public class PartidaDAOImpl implements IPartidaDAO {

    @Override
    public List<Partida> getPartidasByJugador(int jugadorId) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            Map<String, Object> params = new HashMap<>();
            params.put("jugadorId", jugadorId);
            return session.findAll(Partida.class, params);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public List<Partida> getPartidas() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            return session.findAll(Partida.class);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public void addPartida(Session session, Partida partida) {
        session.save(partida);
    }

    @Override
    public void clear() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.deleteAll(Partida.class);
        } finally {
            if (session != null) session.close();
        }
    }
}
