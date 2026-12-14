package edu.upc.dsa.orm;

import edu.upc.dsa.ConfigBDPruebas;
import edu.upc.dsa.db.DBUtils;
import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.orm.dao.IInventarioDAO;
import edu.upc.dsa.orm.dao.IJugadorDAO;
import edu.upc.dsa.orm.dao.IObjetoDAO;
import edu.upc.dsa.orm.dao.InventarioDAOImpl;
import edu.upc.dsa.orm.dao.JugadorDAOImpl;
import edu.upc.dsa.orm.dao.ObjetoDAOImpl;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/**
 * DAO de objetos e inventario con MariaDB (base de datos examrush_test).
 * Si no hay MariaDB el test sale como "skipped".
 */
public class TiendaDAOTest {
    static {
        ConfigBDPruebas.usarBaseDeDatosDeTests();
    }

    private IJugadorDAO jugadorDAO;
    private IObjetoDAO objetoDAO;
    private IInventarioDAO inventarioDAO;

    @Before
    public void setUp() {
        Assume.assumeTrue("MariaDB no disponible: se salta el test", DBUtils.isAvailable());
        jugadorDAO = new JugadorDAOImpl();
        objetoDAO = new ObjetoDAOImpl();
        inventarioDAO = new InventarioDAOImpl();
    }

    @Test
    public void objetoEInventario() {
        int jugadorId = jugadorDAO.addJugador("Test tienda", "tienda" + System.currentTimeMillis() + "@examrush.es", "hash");
        Objeto cafe = objetoDAO.addObjeto(new Objeto(0, "Café test", "Para el test", 10.0, 5, "+10 s"));
        Assert.assertTrue(cafe.getId() > 0);
        Assert.assertEquals("Café test", objetoDAO.getObjeto(cafe.getId()).getNombre());

        // Compra dentro de una transacción: se guarda todo junto
        Session session = FactorySession.openSession();
        try {
            session.beginTransaction();
            inventarioDAO.addInventario(session, new Inventario(jugadorId, cafe.getId(), cafe.getNombre(), 2));
            cafe.setExistencias(3);
            objetoDAO.updateObjeto(session, cafe);
            session.commit();
        } finally {
            session.close();
        }
        Assert.assertEquals(1, inventarioDAO.getInventarioByJugador(jugadorId).size());
        Assert.assertEquals(2, inventarioDAO.getInventarioByJugador(jugadorId).get(0).getCantidad());
        Assert.assertEquals(3, objetoDAO.getObjeto(cafe.getId()).getExistencias());

        // Si algo falla, rollback: no se guarda nada
        session = FactorySession.openSession();
        try {
            session.beginTransaction();
            cafe.setExistencias(0);
            objetoDAO.updateObjeto(session, cafe);
            session.rollback();
        } finally {
            session.close();
        }
        Assert.assertEquals(3, objetoDAO.getObjeto(cafe.getId()).getExistencias());

        jugadorDAO.deleteJugador(jugadorId);   // ON DELETE CASCADE borra su inventario
        Assert.assertEquals(0, inventarioDAO.getInventarioByJugador(jugadorId).size());
    }
}
