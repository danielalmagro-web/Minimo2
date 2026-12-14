package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** DAO de Inventario: una fila por jugador y objeto con la cantidad que tiene. */
public class InventarioDAOImpl implements IInventarioDAO {

    @Override
    public List<Inventario> getInventarioByJugador(int jugadorId) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            Map<String, Object> params = new HashMap<>();
            params.put("jugadorId", jugadorId);
            return session.findAll(Inventario.class, params);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Inventario getInventario(Session session, int jugadorId, int objetoId) {
        Map<String, Object> params = new HashMap<>();
        params.put("jugadorId", jugadorId);
        params.put("objetoId", objetoId);
        List<Inventario> lista = session.findAll(Inventario.class, params);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public void addInventario(Session session, Inventario inventario) {
        session.save(inventario);
    }

    @Override
    public void updateInventario(Session session, Inventario inventario) {
        session.update(inventario);
    }

    @Override
    public void deleteInventario(Session session, Inventario inventario) {
        session.delete(inventario);
    }

    @Override
    public void clear() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.deleteAll(Inventario.class);
        } finally {
            if (session != null) session.close();
        }
    }
}
