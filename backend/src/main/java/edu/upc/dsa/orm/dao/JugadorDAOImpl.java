package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO de Jugador (patrón DAO):
 * abrir sesión -> operación del ORM -> cerrar sesión (siempre, en el finally).
 */
public class JugadorDAOImpl implements IJugadorDAO {
    final static Logger logger = Logger.getLogger(JugadorDAOImpl.class);

    @Override
    public int addJugador(String nombre, String email, String passwordHash) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            Jugador jugador = new Jugador(0, nombre, email, passwordHash);
            session.save(jugador);          // INSERT; el ORM pone en jugador el id generado
            logger.info("Jugador insertado en la BD: " + jugador);
            return jugador.getId();
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Jugador getJugador(int jugadorId) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            return session.get(Jugador.class, jugadorId);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Jugador getJugadorByEmail(String email) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            Map<String, Object> params = new HashMap<>();
            params.put("email", email);
            List<Jugador> lista = session.findAll(Jugador.class, params);
            return lista.isEmpty() ? null : lista.get(0);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public List<Jugador> getJugadores() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            return session.findAll(Jugador.class);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public void updateSaldo(int jugadorId, double saldo) {
        Jugador jugador = this.getJugador(jugadorId);
        if (jugador == null) return;
        jugador.setSaldo(saldo);
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.update(jugador);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public void deleteJugador(int jugadorId) {
        Jugador jugador = this.getJugador(jugadorId);
        if (jugador == null) return;
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.delete(jugador);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Jugador getJugador(Session session, int jugadorId) {
        return session.get(Jugador.class, jugadorId);
    }

    @Override
    public void updateJugador(Session session, Jugador jugador) {
        session.update(jugador);
    }

    @Override
    public void clear() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.deleteAll(Jugador.class);
        } finally {
            if (session != null) session.close();
        }
    }
}
