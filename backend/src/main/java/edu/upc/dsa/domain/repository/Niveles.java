package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Nivel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Los 5 niveles del juego y las reglas de nota y estrellas.
 *
 *  Nivel  Asignatura  Escenario                 10 =   Tiempo  Distracciones  Caen/s  Velocidad  Aprobar
 *    1       IO       Mesa de ping pong         300     45 s       25 %        2.0      x1.00      5
 *    2       PP       Cafetería de la uni       400     43 s       32 %        2.6      x1.15      5
 *    3       SO       Biblioteca                500     40 s       40 %        3.5      x1.30      5
 *    4       DSA      Pasillo antes de clase    650     38 s       48 %        4.5      x1.45      5
 *    5       EA       Aula de examen            800     35 s       55 %        6.0      x1.60      6
 *
 * Además, dentro de cada partida lo que cae va cada vez más rápido (lo hacen Android y Unity).
 */
public final class Niveles {

    public static final int NUM_NIVELES = 5;

    private static final List<Nivel> NIVELES = Arrays.asList(
            new Nivel(1, "IO", "Mesa de ping pong", 300, 45, 25, 2.0, 1.00, 5.0),
            new Nivel(2, "PP", "Cafetería de la uni", 400, 43, 32, 2.6, 1.15, 5.0),
            new Nivel(3, "SO", "Biblioteca", 500, 40, 40, 3.5, 1.30, 5.0),
            new Nivel(4, "DSA", "Pasillo antes de entrar a clase", 650, 38, 48, 4.5, 1.45, 5.0),
            new Nivel(5, "EA", "Aula de examen", 800, 35, 55, 6.0, 1.60, 6.0)
    );

    private Niveles() {
    }

    public static List<Nivel> getNiveles() {
        return new ArrayList<>(NIVELES);
    }

    /** null si el número no corresponde a ningún nivel. */
    public static Nivel getNivel(int numero) {
        for (Nivel n : NIVELES) {
            if (n.getNumero() == numero) return n;
        }
        return null;
    }

    /**
     * Nota del examen (0-10, con un decimal): proporcional a los puntos que pide el nivel.
     * Ejemplo nivel 1 (300 puntos = 10): 150 puntos -> 5.0 · 270 -> 9.0 · 400 -> 10.0
     */
    public static double calcularNota(Nivel nivel, int puntuacion) {
        double nota = puntuacion * 10.0 / nivel.getPuntosParaDiez();
        return Math.min(10.0, Math.round(nota * 10) / 10.0);
    }

    /** Estrellas según la nota: 5 -> 1 estrella · 7 -> 2 · 9 -> 3 (suspendido: 0). */
    public static int calcularEstrellas(double nota) {
        if (nota >= 9) return 3;
        if (nota >= 7) return 2;
        if (nota >= 5) return 1;
        return 0;
    }

    /**
     * Monedas que se ganan al acabar un examen: más nivel y mejor nota, más monedas.
     * monedas = nota x (nivel + 2)   ->  IO con un 10: 30 · EA con un 10: 70 · IO con un 5: 15
     */
    public static int calcularMonedas(Nivel nivel, double nota) {
        return (int) Math.round(nota * (nivel.getNumero() + 2));
    }

    public static boolean aprobado(Nivel nivel, double nota) {
        return nota >= nivel.getNotaMinima();
    }
}
