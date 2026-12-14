package edu.upc.dsa;

import edu.upc.dsa.domain.models.Nivel;
import edu.upc.dsa.domain.repository.Niveles;
import org.junit.Assert;
import org.junit.Test;

/** Reglas de los niveles: no necesitan base de datos. */
public class NivelesTest {

    @Test
    public void cincoNivelesCadaVezMasDificiles() {
        Assert.assertEquals(5, Niveles.getNiveles().size());
        Assert.assertEquals("IO", Niveles.getNivel(1).getCodigo());
        Assert.assertEquals("EA", Niveles.getNivel(5).getCodigo());
        Assert.assertNull(Niveles.getNivel(6));
        for (int i = 2; i <= Niveles.NUM_NIVELES; i++) {
            Nivel anterior = Niveles.getNivel(i - 1), nivel = Niveles.getNivel(i);
            Assert.assertTrue(nivel.getPuntosParaDiez() > anterior.getPuntosParaDiez());
            Assert.assertTrue(nivel.getDuracionSegundos() < anterior.getDuracionSegundos());
            Assert.assertTrue(nivel.getProbDistraccion() > anterior.getProbDistraccion());
            Assert.assertTrue(nivel.getVelocidad() > anterior.getVelocidad());
        }
    }

    @Test
    public void notaProporcionalALosPuntosDelNivel() {
        Nivel io = Niveles.getNivel(1);   // 300 puntos = 10
        Assert.assertEquals(0.0, Niveles.calcularNota(io, 0), 0.001);
        Assert.assertEquals(5.0, Niveles.calcularNota(io, 150), 0.001);
        Assert.assertEquals(9.0, Niveles.calcularNota(io, 270), 0.001);
        Assert.assertEquals(10.0, Niveles.calcularNota(io, 300), 0.001);
        Assert.assertEquals(10.0, Niveles.calcularNota(io, 900), 0.001);   // nunca más de 10
        Assert.assertEquals(3.3, Niveles.calcularNota(io, 100), 0.001);    // antes 100 puntos era un 10

        Nivel ea = Niveles.getNivel(5);   // 800 puntos = 10
        Assert.assertEquals(5.0, Niveles.calcularNota(ea, 400), 0.001);
        Assert.assertFalse(Niveles.aprobado(ea, 5.0));                     // EA pide un 6
        Assert.assertTrue(Niveles.aprobado(ea, 6.0));
    }

    @Test
    public void estrellas() {
        Assert.assertEquals(0, Niveles.calcularEstrellas(4.9));
        Assert.assertEquals(1, Niveles.calcularEstrellas(5.0));
        Assert.assertEquals(1, Niveles.calcularEstrellas(6.9));
        Assert.assertEquals(2, Niveles.calcularEstrellas(7.0));
        Assert.assertEquals(3, Niveles.calcularEstrellas(9.0));
        Assert.assertEquals(3, Niveles.calcularEstrellas(10.0));
    }

    @Test
    public void monedasSegunNivelYNota() {
        Assert.assertEquals(30, Niveles.calcularMonedas(Niveles.getNivel(1), 10.0));
        Assert.assertEquals(15, Niveles.calcularMonedas(Niveles.getNivel(1), 5.0));
        Assert.assertEquals(70, Niveles.calcularMonedas(Niveles.getNivel(5), 10.0));
        Assert.assertTrue(Niveles.calcularMonedas(Niveles.getNivel(3), 8.0) > Niveles.calcularMonedas(Niveles.getNivel(2), 8.0));
        Assert.assertEquals(0, Niveles.calcularMonedas(Niveles.getNivel(1), 0.0));
    }
}
