package edu.upc.dsa.orm.dao;

import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.orm.Session;

import java.util.List;

/** Acceso a los objetos de la tienda guardados en MariaDB. */
public interface IObjetoDAO {
    Objeto addObjeto(Objeto objeto);
    Objeto getObjeto(int objetoId);
    List<Objeto> getObjetos();

    // Dentro de una transacción
    Objeto getObjeto(Session session, int objetoId);
    void updateObjeto(Session session, Objeto objeto);

    void clear();
}
