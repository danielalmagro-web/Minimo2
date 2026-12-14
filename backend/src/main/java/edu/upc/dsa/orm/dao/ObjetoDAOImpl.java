package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import org.apache.log4j.Logger;

import java.util.List;

/** DAO de Objeto: abrir sesión -> operación del ORM -> cerrar sesión. */
public class ObjetoDAOImpl implements IObjetoDAO {
    final static Logger logger = Logger.getLogger(ObjetoDAOImpl.class);

    @Override
    public Objeto addObjeto(Objeto objeto) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.save(objeto);           // el ORM pone el id generado por MariaDB
            logger.info("Objeto insertado en la BD: " + objeto);
            return objeto;
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Objeto getObjeto(int objetoId) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            return session.get(Objeto.class, objetoId);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public List<Objeto> getObjetos() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            return session.findAll(Objeto.class);
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public Objeto getObjeto(Session session, int objetoId) {
        return session.get(Objeto.class, objetoId);
    }

    @Override
    public void updateObjeto(Session session, Objeto objeto) {
        session.update(objeto);
    }

    @Override
    public void clear() {
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.deleteAll(Objeto.class);
        } finally {
            if (session != null) session.close();
        }
    }
}
