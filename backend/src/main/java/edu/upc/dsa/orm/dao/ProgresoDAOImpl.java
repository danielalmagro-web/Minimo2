package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Progreso;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** DAO de Progreso. */
public class ProgresoDAOImpl implements IProgresoDAO {

    @Override
    public List<Progreso> getProgresoByJugador(int jugadorId) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            Map<String, Object> params = new HashMap<>();
            params.put("jugadorId", jugadorId);
            return session.findAll(Progreso.class, params);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Progreso getProgreso(Session session, int jugadorId, int nivel) {
        Map<String, Object> params = new HashMap<>();
        params.put("jugadorId", jugadorId);
        params.put("nivel", nivel);
        List<Progreso> lista = session.findAll(Progreso.class, params);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public void addProgreso(Session session, Progreso progreso) {
        session.save(progreso);
    }

    @Override
    public void updateProgreso(Session session, Progreso progreso) {
        session.update(progreso);
    }

    @Override
    public void clear() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.deleteAll(Progreso.class);
        } finally {
            if (session != null) session.close();
        }
    }
}
