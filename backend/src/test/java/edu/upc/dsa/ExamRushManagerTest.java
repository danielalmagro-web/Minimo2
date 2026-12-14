package edu.upc.dsa;

import edu.upc.dsa.db.DBUtils;
import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.repository.ExamRushManager;
import edu.upc.dsa.domain.repository.ExamRushManagerImpl;
import edu.upc.dsa.domain.to.ProgresoTO;
import edu.upc.dsa.domain.to.RankingTO;
import edu.upc.dsa.exceptions.*;
import org.junit.After;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Tests del gestor con MariaDB (base de datos examrush_test, se vacía en cada test).
 * Sin MariaDB salen como "skipped".
 */
public class ExamRushManagerTest {
    static {
        ConfigBDPruebas.usarBaseDeDatosDeTests();
    }

    ExamRushManager em;
    Jugador alex;
    Objeto apuntes;

    @Before
    public void setUp() throws Exception {
        Assume.assumeTrue("MariaDB no disponible: se salta el test", DBUtils.isAvailable());
        this.em = ExamRushManagerImpl.getInstance();
        this.em.clear();
        this.alex = this.em.registrar("Alex", "alex@example.com", "exam1234", "exam1234");
        this.apuntes = this.em.addObjeto("Apuntes de Java", "Resumen", 20.0, 3);
    }

    @After
    public void tearDown() {
        // Es un Singleton: dejamos los datos limpios para el siguiente test
        if (this.em != null) this.em.clear();
    }

    @Test
    public void registrarTest() throws Exception {
        Assert.assertEquals(1, em.numJugadores());
        Assert.assertEquals(100.0, alex.getSaldo(), 0.001);
        Assert.assertNotEquals("exam1234", alex.getPasswordHash());

        em.registrar("Sam", "sam@example.com", "secreto1", "secreto1");
        Assert.assertEquals(2, em.numJugadores());
    }

    @Test
    public void registrarErroresTest() {
        Assert.assertThrows(DatosIncorrectosException.class, () ->
                em.registrar("Sam", "sam@example.com", "secreto1", "secreto2"));
        Assert.assertThrows(DatosIncorrectosException.class, () ->
                em.registrar("Sam", "no-es-email", "secreto1", "secreto1"));
        Assert.assertThrows(DatosIncorrectosException.class, () ->
                em.registrar("Sam", "sam@example.com", "123", "123"));
        Assert.assertThrows(EmailYaRegistradoException.class, () ->
                em.registrar("Otro", "ALEX@example.com", "exam1234", "exam1234"));
        Assert.assertEquals(1, em.numJugadores());
    }

    @Test
    public void loginTest() throws Exception {
        Jugador j = em.login("alex@example.com", "exam1234");
        Assert.assertEquals(alex.getId(), j.getId());

        Assert.assertThrows(CredencialesIncorrectasException.class, () ->
                em.login("alex@example.com", "malaclave"));
        Assert.assertThrows(CredencialesIncorrectasException.class, () ->
                em.login("nadie@example.com", "exam1234"));
    }

    @Test
    public void comprarYDevolverTest() throws Exception {
        Inventario inv = em.comprar(alex.getId(), apuntes.getId(), 1);
        Assert.assertEquals(1, inv.getCantidad());
        Assert.assertEquals(80.0, em.getJugador(alex.getId()).getSaldo(), 0.001);
        Assert.assertEquals(2, em.getObjeto(apuntes.getId()).getExistencias());
        Assert.assertEquals(1, em.getInventario(alex.getId()).size());

        inv = em.devolver(alex.getId(), apuntes.getId(), 1);
        Assert.assertEquals(0, inv.getCantidad());
        Assert.assertEquals(100.0, em.getJugador(alex.getId()).getSaldo(), 0.001);
        Assert.assertEquals(3, em.getObjeto(apuntes.getId()).getExistencias());
        Assert.assertEquals(0, em.getInventario(alex.getId()).size());
    }

    @Test
    public void comprarErroresTest() throws Exception {
        Assert.assertThrows(OperacionNoPermitidaException.class, () ->
                em.comprar(alex.getId(), apuntes.getId(), 4));          // solo hay 3
        Objeto caro = em.addObjeto("Portátil", "Muy caro", 500.0, 1);
        Assert.assertThrows(OperacionNoPermitidaException.class, () ->
                em.comprar(alex.getId(), caro.getId(), 1));             // saldo insuficiente
        Assert.assertThrows(OperacionNoPermitidaException.class, () ->
                em.devolver(alex.getId(), apuntes.getId(), 1));         // no lo tiene
        Assert.assertThrows(JugadorNotFoundException.class, () ->
                em.comprar(999, apuntes.getId(), 1));
        Assert.assertThrows(ObjetoNotFoundException.class, () ->
                em.comprar(alex.getId(), 999, 1));
        Assert.assertThrows(DatosIncorrectosException.class, () ->
                em.comprar(alex.getId(), apuntes.getId(), 0));
        Assert.assertThrows(DatosIncorrectosException.class, () ->
                em.comprar(alex.getId(), apuntes.getId(), 11));         // máximo 10 por compra
    }

    @Test
    public void partidasYRankingTest() throws Exception {
        Jugador sam = em.registrar("Sam", "sam@example.com", "secreto1", "secreto1");
        Partida p = em.registrarPartida(alex.getId(), 1, 270, 45);    // nivel 1: 300 puntos = 10
        Assert.assertEquals(9.0, p.getNotaExamen(), 0.001);
        Assert.assertEquals(3, p.getEstrellas());
        Assert.assertEquals(1, p.getNivel());
        em.registrarPartida(sam.getId(), 1, 320, 45);
        em.registrarPartida(alex.getId(), 1, 30, 45);

        Assert.assertEquals(2, em.getPartidas(alex.getId()).size());
        Assert.assertEquals(30, em.getPartidas(alex.getId()).get(0).getPuntuacion()); // la más reciente primero

        List<RankingTO> ranking = em.getRanking(10);
        Assert.assertEquals(3, ranking.size());
        Assert.assertEquals("Sam", ranking.get(0).getNombre());
        Assert.assertEquals(1, ranking.get(0).getPuesto());
        Assert.assertEquals(270, ranking.get(1).getPuntuacion());

        Assert.assertEquals(1, em.getRanking(1).size());
        Assert.assertEquals(3, em.getRanking(10, 1).size());
        Assert.assertEquals(0, em.getRanking(10, 2).size());
        Assert.assertThrows(DatosIncorrectosException.class, () -> em.getRanking(0));
        Assert.assertThrows(NivelNotFoundException.class, () -> em.getRanking(10, 7));
        Assert.assertThrows(JugadorNotFoundException.class, () -> em.registrarPartida(999, 1, 10, 45));
        Assert.assertThrows(NivelNotFoundException.class, () -> em.registrarPartida(alex.getId(), 6, 10, 45));
    }

    @Test
    public void progresoYDesbloqueoTest() throws Exception {
        ProgresoTO progreso = em.getProgreso(alex.getId());
        Assert.assertEquals(5, progreso.getNiveles().size());
        Assert.assertEquals(1, progreso.getNivelMaximo());           // al empezar solo IO
        Assert.assertTrue(progreso.getNiveles().get(0).isDesbloqueado());
        Assert.assertFalse(progreso.getNiveles().get(1).isDesbloqueado());

        // PP está bloqueado hasta aprobar IO
        Assert.assertThrows(OperacionNoPermitidaException.class, () -> em.registrarPartida(alex.getId(), 2, 100, 43));

        em.registrarPartida(alex.getId(), 1, 120, 45);               // 4.0: suspendido
        Assert.assertEquals(1, em.getProgreso(alex.getId()).getNivelMaximo());

        em.registrarPartida(alex.getId(), 1, 225, 45);               // 7.5: aprobado, 2 estrellas
        progreso = em.getProgreso(alex.getId());
        Assert.assertEquals(2, progreso.getNivelMaximo());
        Assert.assertEquals(7.5, progreso.getNiveles().get(0).getMejorNota(), 0.001);
        Assert.assertEquals(2, progreso.getNiveles().get(0).getEstrellas());
        Assert.assertTrue(progreso.getNiveles().get(0).isAprobado());

        em.registrarPartida(alex.getId(), 1, 60, 45);                // una peor no baja la mejor nota
        progreso = em.getProgreso(alex.getId());
        Assert.assertEquals(7.5, progreso.getNiveles().get(0).getMejorNota(), 0.001);
        Assert.assertEquals(2, progreso.getEstrellasTotales());

        Partida pp = em.registrarPartida(alex.getId(), 2, 400, 43);  // ya se puede jugar PP
        Assert.assertEquals(10.0, pp.getNotaExamen(), 0.001);
        Assert.assertEquals(3, em.getProgreso(alex.getId()).getNivelMaximo());
        Assert.assertEquals(5, em.getProgreso(alex.getId()).getEstrellasTotales());
    }

    @Test
    public void monedasYObjetoGastadoTest() throws Exception {
        em.comprar(alex.getId(), apuntes.getId(), 2);                 // 100 - 40 = 60 de saldo
        Partida p = em.registrarPartida(alex.getId(), 1, 300, 45, apuntes.getId());
        Assert.assertEquals(10.0, p.getNotaExamen(), 0.001);
        Assert.assertEquals(30, p.getMonedas());                      // nivel 1 con un 10
        Assert.assertEquals(90.0, em.getJugador(alex.getId()).getSaldo(), 0.001);
        Assert.assertEquals(1, em.getInventario(alex.getId()).get(0).getCantidad());   // se ha gastado uno

        em.registrarPartida(alex.getId(), 1, 150, 45, apuntes.getId());
        Assert.assertEquals(0, em.getInventario(alex.getId()).size());               // ya no le quedan

        // Sin el objeto -> 409 y no se guarda nada (ni partida ni monedas)
        double saldo = em.getJugador(alex.getId()).getSaldo();
        Assert.assertThrows(OperacionNoPermitidaException.class, () ->
                em.registrarPartida(alex.getId(), 1, 300, 45, apuntes.getId()));
        Assert.assertEquals(saldo, em.getJugador(alex.getId()).getSaldo(), 0.001);
        Assert.assertEquals(2, em.getPartidas(alex.getId()).size());
        Assert.assertThrows(ObjetoNotFoundException.class, () ->
                em.registrarPartida(alex.getId(), 1, 300, 45, 999));
    }
}
