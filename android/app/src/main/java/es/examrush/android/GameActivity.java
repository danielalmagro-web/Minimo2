package es.examrush.android;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import static es.examrush.android.ApiModels.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Partida de Exam Rush con estilo de juego: el estudiante (abajo) se mueve arrastrando el dedo,
 * recoge libros (+10) y esquiva distracciones (-5) durante 45 segundos.
 * Se juega un nivel (asignatura) elegido en el mapa de niveles (LevelsActivity).
 * La dificultad viene del backend (GET /niveles): cada nivel dura menos, cae más cosas, hay más
 * distracciones y todo va más rápido. Además, dentro de la partida la velocidad va subiendo.
 *
 * Antes de empezar el nivel se elige UNA ventaja del inventario (en LevelsActivity), que se gasta
 * al guardar la partida. Los objetos de la tienda NO dan puntos, dan ventajas:
 *  - Café de biblioteca  -> +10 segundos de partida
 *  - Apuntes de Java     -> los libros valen el doble durante los 10 primeros segundos
 *  - Cuaderno técnico    -> escudo: ignora la primera distracción que te toque
 */
public class GameActivity extends AppCompatActivity {
    private static final int FRAME_MS = 40;
    private static final float CAIDA_BASE = 0.012f;      // parte de la pantalla que baja cada frame a velocidad x1
    private static final float ACELERACION = 0.5f;       // al final del examen todo cae un 50 % más rápido

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final List<Item> items = new ArrayList<>();

    private long playerId;
    private Nivel nivel;                 // nivel que se juega (viene del mapa de niveles)
    private TextView hud;
    private GameView view;
    private boolean running, finished;
    private int score, timeLeft, duracionTotal, ticks;

    // Ventaja elegida antes del nivel (se gasta del inventario)
    private long objetoId;
    private boolean cafe, apuntes, escudo;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        playerId = SessionStore.playerId(this);
        if (playerId < 1) {
            Toast.makeText(this, "Inicia sesión para jugar.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class)); finish(); return;
        }
        String json = getIntent().getStringExtra(LevelsActivity.EXTRA_NIVEL);
        if (json == null) { startActivity(new Intent(this, LevelsActivity.class)); finish(); return; }
        nivel = new Gson().fromJson(json, Nivel.class);
        LinearLayout page = Ui.page(this);
        page.setBackgroundColor(Color.rgb(16, 24, 48));
        var back = Ui.button(this, "Volver al mapa"); back.setOnClickListener(v -> finish()); page.addView(back);
        hud = Ui.text(this, nivel.nombre); hud.setTextColor(Color.WHITE); page.addView(hud);
        view = new GameView(this);
        page.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);

        objetoId = getIntent().getLongExtra(LevelsActivity.EXTRA_OBJETO, 0L);
        String ventaja = tipoVentaja(getIntent().getStringExtra(LevelsActivity.EXTRA_VENTAJA));
        cafe = "cafe".equals(ventaja);
        apuntes = "apuntes".equals(ventaja);
        escudo = "escudo".equals(ventaja);
        empezar();
    }

    /** Qué ventaja da un objeto de la tienda, según su nombre: "cafe", "apuntes", "escudo" o null. */
    static String tipoVentaja(String nombreObjeto) {
        if (nombreObjeto == null) return null;
        String nombre = nombreObjeto.toLowerCase();
        if (nombre.contains("café") || nombre.contains("cafe")) return "cafe";
        if (nombre.contains("apuntes")) return "apuntes";
        if (nombre.contains("cuaderno")) return "escudo";
        return null;
    }

    static String descripcionVentaja(String nombreObjeto) {
        String tipo = tipoVentaja(nombreObjeto);
        if ("cafe".equals(tipo)) return "+10 segundos";
        if ("apuntes".equals(tipo)) return "libros x2 durante 10 s";
        if ("escudo".equals(tipo)) return "escudo contra una distracción";
        return "sin efecto";
    }

    private void empezar() {
        duracionTotal = nivel.duracionSegundos + (cafe ? 10 : 0);
        timeLeft = duracionTotal;
        score = 0; ticks = 0; items.clear();
        running = true;
        handler.post(frame);
    }

    private final Runnable frame = new Runnable() {
        @Override public void run() {
            if (!running || finished) return;
            ticks++;
            if (ticks % (1000 / FRAME_MS) == 0 && --timeLeft <= 0) { terminar(); return; }
            // Cuántas cosas caen y cuántas son distracciones depende del nivel
            if (random.nextFloat() < nivel.itemsPorSegundo * FRAME_MS / 1000f)
                items.add(new Item(random.nextFloat(), random.nextInt(100) >= nivel.probDistraccion));
            mover();
            actualizarHud();
            view.invalidate();
            handler.postDelayed(this, FRAME_MS);
        }
    };

    private boolean apuntesActivos() { return apuntes && duracionTotal - timeLeft < 10; }

    /** Velocidad de caída: la del nivel, y sube poco a poco hasta +50 % al final del examen. */
    private float velocidadActual() {
        float transcurrido = (duracionTotal - timeLeft) / (float) duracionTotal;
        return (float) nivel.velocidad * (1 + ACELERACION * transcurrido);
    }

    private void mover() {
        float w = view.getWidth(), h = view.getHeight();
        if (w == 0) return;
        RectF jugador = view.playerRect();
        for (Iterator<Item> it = items.iterator(); it.hasNext(); ) {
            Item item = it.next();
            item.y += h * CAIDA_BASE * velocidadActual();
            float cx = item.x * w;
            if (RectF.intersects(jugador, new RectF(cx - 40, item.y - 40, cx + 40, item.y + 40))) {
                if (item.libro) score += apuntesActivos() ? 20 : 10;
                else if (escudo) escudo = false;          // el escudo se gasta con la primera distracción
                else score = Math.max(0, score - 5);
                it.remove();
            } else if (item.y > h + 50) {
                it.remove();
            }
        }
    }

    private void actualizarHud() {
        StringBuilder sb = new StringBuilder(nivel.codigo + "  ·  ⏱ " + timeLeft + " s    ⭐ " + score + " / " + nivel.puntosParaDiez + " puntos");
        sb.append(String.format(java.util.Locale.ROOT, "    🚀 x%.1f", velocidadActual()));
        if (cafe) sb.append("\n☕ +10 s");
        if (apuntesActivos()) sb.append("\n📘 libros x2");
        if (escudo) sb.append("\n🛡 escudo listo");
        hud.setText(sb.toString());
    }

    private void terminar() {
        running = false; finished = true;
        view.invalidate();
        ApiProgress.enqueue(this, ApiClient.api().saveMatch(new PartidaRequest(playerId, nivel.numero, score, duracionTotal, objetoId)), new Callback<Partida>() {
            @Override public void onResponse(Call<Partida> call, Response<Partida> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Pantalla final con la nota, las estrellas y las monedas
                    Intent intent = new Intent(GameActivity.this, ResultActivity.class);
                    intent.putExtra(LevelsActivity.EXTRA_NIVEL, new Gson().toJson(nivel));
                    intent.putExtra(ResultActivity.EXTRA_PARTIDA, new Gson().toJson(response.body()));
                    startActivity(intent);
                    finish();
                } else resultado("Puntuación: " + score + "\n" + Ui.errorMessage(response));
            }
            @Override public void onFailure(Call<Partida> call, Throwable t) {
                resultado("Puntuación: " + score + "\nNo se pudo guardar: sin conexión con la API.");
            }
        });
    }

    private void resultado(String mensaje) {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this).setTitle("¡Examen terminado!").setMessage(mensaje).setCancelable(false)
                .setPositiveButton("Mapa de niveles", (d, w) -> finish())
                .setNegativeButton("Ver ranking", (d, w) -> { startActivity(new Intent(this, RankingActivity.class)); finish(); })
                .show();
    }

    @Override protected void onPause() { super.onPause(); running = false; handler.removeCallbacks(frame); }

    @Override protected void onResume() {
        super.onResume();
        if (!finished && timeLeft > 0 && !running) { running = true; handler.post(frame); }
    }

    private static class Item {
        final float x; final boolean libro; float y = -40;
        Item(float x, boolean libro) { this.x = 0.08f + x * 0.84f; this.libro = libro; }
    }

    /** Dibuja la partida con Canvas: fondo del nivel, estudiante, libros y distracciones. */
    private class GameView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint emoji = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float playerX = 0.5f;

        GameView(Context context) {
            super(context);
            emoji.setTextSize(64); emoji.setTextAlign(Paint.Align.CENTER);
        }

        RectF playerRect() {
            float w = getWidth(), h = getHeight(), cx = playerX * w;
            return new RectF(cx - 90, h - 150, cx + 90, h - 60);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (getWidth() > 0) playerX = Math.max(0.1f, Math.min(0.9f, e.getX() / getWidth()));
            return true;
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            // Fondo del nivel: ping pong, cafetería, biblioteca, pasillo o aula de examen
            Escenarios.dibujar(canvas, nivel.numero, w, h, paint);

            for (Item item : items) canvas.drawText(item.libro ? "📚" : distraccion(item), item.x * w, item.y + 22, emoji);

            // Estudiante (con aura dorada si tiene el escudo)
            RectF p = playerRect();
            if (escudo) { paint.setColor(Color.argb(90, 255, 215, 0)); canvas.drawRoundRect(new RectF(p.left - 14, p.top - 14, p.right + 14, p.bottom + 14), 40, 40, paint); }
            paint.setColor(Color.rgb(0, 92, 170)); canvas.drawRoundRect(p, 28, 28, paint);
            paint.setColor(Color.WHITE); paint.setTextSize(40); paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("EETAC", p.centerX(), p.centerY() + 14, paint);

            if (finished) {
                paint.setColor(Color.argb(170, 0, 0, 0)); canvas.drawRect(0, 0, w, h, paint);
                paint.setColor(Color.WHITE); paint.setTextSize(64);
                canvas.drawText("Fin del examen", w / 2, h / 2, paint);
            }
        }

        private String distraccion(Item item) {
            int n = (int) (item.x * 1000) % 3;
            return n == 0 ? "📱" : n == 1 ? "🎮" : "💤";
        }
    }
}
