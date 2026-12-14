package edu.upc.dsa.orm;

import edu.upc.dsa.orm.dao.IJugadorDAO;
import edu.upc.dsa.orm.dao.JugadorDAOImpl;
import edu.upc.dsa.ConfigBDPruebas;
import edu.upc.dsa.db.DBUtils;
import edu.upc.dsa.domain.models.Jugador;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/**
 * Test con base de datos real. Si no hay MariaDB (por ejemplo en GitHub Actions)
 * el test se marca como "skipped" en lugar de fallar.
 */
public class JugadorDAOTest {
    static {
        ConfigBDPruebas.usarBaseDeDatosDeTests();
    }

    private IJugadorDAO dao;

    @Before
    public void setUp() {
        Assume.assumeTrue("MariaDB no disponible: se salta el test", DBUtils.isAvailable());
        dao = new JugadorDAOImpl();
    }

    @Test
    public void insertarYLeer() {
        String email = "test" + System.currentTimeMillis() + "@examrush.es";
        int id = dao.addJugador("Test ORM", email, "hash");
        Assert.assertTrue(id > 0);

        Jugador j = dao.getJugador(id);
        Assert.assertEquals("Test ORM", j.getNombre());
        Assert.assertEquals(email, dao.getJugadorByEmail(email).getEmail());
        Assert.assertEquals(Jugador.SALDO_INICIAL, j.getSaldo(), 0.001);

        dao.updateSaldo(id, 42.0);
        Assert.assertEquals(42.0, dao.getJugador(id).getSaldo(), 0.001);

        dao.deleteJugador(id);
        Assert.assertNull(dao.getJugador(id));
    }
}
