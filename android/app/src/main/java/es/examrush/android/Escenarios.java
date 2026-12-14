package es.examrush.android;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Fondos de cada nivel dibujados con Canvas (sin imágenes):
 *  1 IO  -> mesa de ping pong        2 PP -> cafetería de la uni      3 SO -> biblioteca
 *  4 DSA -> pasillo antes de clase   5 EA -> aula de examen
 */
final class Escenarios {
    private Escenarios() {}

    static void dibujar(Canvas c, int nivel, float w, float h, Paint p) {
        p.setStrokeWidth(4);
        switch (nivel) {
            case 1: pingPong(c, w, h, p); break;
            case 2: cafeteria(c, w, h, p); break;
            case 3: biblioteca(c, w, h, p); break;
            case 4: pasillo(c, w, h, p); break;
            default: aulaExamen(c, w, h, p); break;
        }
    }

    /** Suelo gris y la mesa azul vista desde arriba, con la red en medio. */
    private static void pingPong(Canvas c, float w, float h, Paint p) {
        p.setColor(Color.rgb(70, 74, 82)); c.drawRect(0, 0, w, h, p);
        RectF mesa = new RectF(w * 0.08f, h * 0.06f, w * 0.92f, h * 0.84f);
        p.setColor(Color.rgb(16, 82, 150)); c.drawRect(mesa, p);
        p.setColor(Color.WHITE); p.setStrokeWidth(6);
        c.drawLine(mesa.left, mesa.top, mesa.right, mesa.top, p);
        c.drawLine(mesa.left, mesa.bottom, mesa.right, mesa.bottom, p);
        c.drawLine(mesa.left, mesa.top, mesa.left, mesa.bottom, p);
        c.drawLine(mesa.right, mesa.top, mesa.right, mesa.bottom, p);
        c.drawLine(w / 2, mesa.top, w / 2, mesa.bottom, p);                 // línea central
        p.setColor(Color.rgb(30, 30, 30)); p.setStrokeWidth(10);
        float red = (mesa.top + mesa.bottom) / 2;
        c.drawLine(mesa.left - 20, red, mesa.right + 20, red, p);           // la red
        p.setColor(Color.rgb(255, 140, 0)); c.drawCircle(w * 0.7f, h * 0.25f, 14, p);   // pelota
    }

    /** Pared con la barra y las cafeteras, y mesas con tazas. */
    private static void cafeteria(Canvas c, float w, float h, Paint p) {
        p.setColor(Color.rgb(214, 176, 134)); c.drawRect(0, 0, w, h, p);
        p.setColor(Color.rgb(120, 72, 40)); c.drawRect(0, h * 0.18f, w, h * 0.30f, p);      // barra
        p.setColor(Color.rgb(60, 60, 60));
        for (int i = 0; i < 3; i++) c.drawRect(w * (0.15f + i * 0.3f), h * 0.08f, w * (0.25f + i * 0.3f), h * 0.18f, p); // cafeteras
        p.setColor(Color.rgb(160, 110, 70)); c.drawRect(0, h * 0.84f, w, h, p);             // suelo de madera
        for (int fila = 0; fila < 2; fila++) {
            for (int col = 0; col < 2; col++) {
                float cx = w * (0.28f + col * 0.44f), cy = h * (0.45f + fila * 0.22f);
                p.setColor(Color.rgb(245, 240, 230)); c.drawCircle(cx, cy, w * 0.11f, p);    // mesa redonda
                p.setColor(Color.rgb(110, 60, 30)); c.drawCircle(cx, cy, 14, p);             // taza de café
            }
        }
    }

    /** Estanterías llenas de libros de colores. */
    private static void biblioteca(Canvas c, float w, float h, Paint p) {
        p.setColor(Color.rgb(92, 58, 34)); c.drawRect(0, 0, w, h, p);
        int[] colores = {Color.rgb(180, 40, 40), Color.rgb(40, 110, 60), Color.rgb(30, 70, 140), Color.rgb(200, 160, 40), Color.rgb(120, 60, 130)};
        for (int estante = 0; estante < 5; estante++) {
            float base = h * (0.16f + estante * 0.16f);
            p.setColor(Color.rgb(60, 36, 20)); c.drawRect(0, base, w, base + 12, p);          // balda
            float x = 10;
            int i = estante;
            while (x < w - 10) {
                float ancho = 18 + (i * 7) % 16, alto = h * 0.10f - (i * 5) % 20;
                p.setColor(colores[i % colores.length]);
                c.drawRect(x, base - alto, x + ancho, base, p);
                x += ancho + 4; i++;
            }
        }
        p.setColor(Color.argb(70, 0, 0, 0)); c.drawRect(0, h * 0.84f, w, h, p);
    }

    /** Pasillo en perspectiva con taquillas y la puerta del aula al fondo. */
    private static void pasillo(Canvas c, float w, float h, Paint p) {
        p.setColor(Color.rgb(225, 225, 215)); c.drawRect(0, 0, w, h, p);
        p.setColor(Color.rgb(150, 150, 140)); c.drawRect(0, h * 0.55f, w, h, p);            // suelo
        p.setColor(Color.rgb(90, 90, 85)); p.setStrokeWidth(3);
        c.drawLine(0, h, w * 0.38f, h * 0.55f, p);                                          // líneas de fuga
        c.drawLine(w, h, w * 0.62f, h * 0.55f, p);
        p.setColor(Color.rgb(120, 80, 40)); c.drawRect(w * 0.42f, h * 0.30f, w * 0.58f, h * 0.55f, p);   // puerta
        p.setColor(Color.rgb(255, 230, 120)); c.drawRect(w * 0.45f, h * 0.33f, w * 0.55f, h * 0.38f, p); // cartel
        p.setColor(Color.rgb(60, 120, 170));
        for (int i = 0; i < 4; i++) {                                                       // taquillas
            float x = i * w * 0.09f;
            c.drawRect(x + 4, h * 0.15f + i * 12, x + w * 0.08f, h * 0.70f - i * 10, p);
            c.drawRect(w - x - w * 0.08f, h * 0.15f + i * 12, w - x - 4, h * 0.70f - i * 10, p);
        }
    }

    /** Pizarra con "EXAMEN" y filas de mesas. */
    private static void aulaExamen(Canvas c, float w, float h, Paint p) {
        p.setColor(Color.rgb(236, 230, 214)); c.drawRect(0, 0, w, h, p);
        p.setColor(Color.rgb(28, 64, 52)); c.drawRect(w * 0.08f, h * 0.04f, w * 0.92f, h * 0.24f, p);     // pizarra
        p.setColor(Color.WHITE); p.setTextSize(56); p.setTextAlign(Paint.Align.CENTER);
        c.drawText("EXAMEN FINAL", w / 2, h * 0.16f, p);
        p.setColor(Color.rgb(170, 120, 70));
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                float x = w * (0.10f + col * 0.30f), y = h * (0.34f + fila * 0.17f);
                c.drawRect(x, y, x + w * 0.20f, y + h * 0.07f, p);
            }
        }
        p.setColor(Color.rgb(140, 100, 60)); c.drawRect(0, h * 0.86f, w, h, p);
    }
}
