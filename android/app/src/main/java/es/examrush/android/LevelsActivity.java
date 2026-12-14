package es.examrush.android;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static es.examrush.android.ApiModels.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Mapa de niveles: un examen por asignatura (IO, PP, SO, DSA, EA).
 * Cada nivel enseña sus estrellas (★ con un 5, ★★ con un 7, ★★★ con un 9) y 🔒 si está bloqueado:
 * el siguiente se desbloquea al aprobar el anterior. Los datos vienen de
 * GET /niveles (dificultad) y GET /jugadores/{id}/progreso (estrellas y desbloqueo).
 *
 * Antes de empezar un nivel se elige UNA ventaja del inventario (café, apuntes o cuaderno):
 * se gasta al jugar, así que hay que volver a comprarla en la tienda.
 */
public class LevelsActivity extends AppCompatActivity {
    static final String EXTRA_NIVEL = "nivel";          // JSON del Nivel que se va a jugar
    static final String EXTRA_OBJETO = "objetoId";      // ventaja elegida (0 = ninguna)
    static final String EXTRA_VENTAJA = "ventaja";      // nombre del objeto elegido
    static final String EXTRA_JUGAR = "jugar";          // al volver de la pantalla final: nivel que hay que empezar

    private long playerId;
    private LinearLayout rows;
    private final Map<Integer, Nivel> niveles = new HashMap<>();
    private int nivelPendiente;      // "Siguiente nivel" o "Repetir" en la pantalla final

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        playerId = SessionStore.playerId(this);
        if (playerId < 1) {
            Toast.makeText(this, "Inicia sesión para jugar.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class)); finish(); return;
        }
        LinearLayout page = Ui.page(this);
        page.addView(Ui.text(this, "Mapa de niveles · elige el examen"));
        var back = Ui.button(this, "Volver al menú"); back.setOnClickListener(v -> finish()); page.addView(back);
        ScrollView scroll = new ScrollView(this);
        rows = new LinearLayout(this); rows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(rows, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(scroll);
        setContentView(page);
        nivelPendiente = getIntent().getIntExtra(EXTRA_JUGAR, 0);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        nivelPendiente = intent.getIntExtra(EXTRA_JUGAR, 0);
    }

    // Al volver de una partida se recarga el mapa (puede haber estrellas nuevas o un nivel desbloqueado)
    @Override protected void onResume() {
        super.onResume();
        if (rows != null) cargar();
    }

    private void cargar() {
        rows.removeAllViews(); rows.addView(Ui.text(this, "Cargando niveles…"));
        ApiProgress.enqueue(this, ApiClient.api().levels(), new Callback<List<Nivel>>() {
            @Override public void onResponse(Call<List<Nivel>> call, Response<List<Nivel>> response) {
                if (!response.isSuccessful() || response.body() == null) { error(Ui.errorMessage(response)); return; }
                niveles.clear();
                for (Nivel n : response.body()) niveles.put(n.numero, n);
                cargarProgreso();
            }
            @Override public void onFailure(Call<List<Nivel>> call, Throwable t) { error("No se pudo conectar con la API."); }
        });
    }

    private void cargarProgreso() {
        ApiProgress.enqueue(this, ApiClient.api().progress(playerId), new Callback<Progreso>() {
            @Override public void onResponse(Call<Progreso> call, Response<Progreso> response) {
                if (!response.isSuccessful() || response.body() == null) { error(Ui.errorMessage(response)); return; }
                pintar(response.body());
            }
            @Override public void onFailure(Call<Progreso> call, Throwable t) { error("No se pudo conectar con la API."); }
        });
    }

    private void pintar(Progreso progreso) {
        rows.removeAllViews();
        rows.addView(Ui.text(this, "Estrellas: " + progreso.estrellasTotales + " / 15"));
        for (NivelProgreso np : progreso.niveles) {
            Button boton = Ui.button(this, texto(np));
            boton.setAllCaps(false);
            boton.setEnabled(np.desbloqueado);
            boton.setTextColor(np.desbloqueado ? Color.BLACK : Color.GRAY);
            boton.setOnClickListener(v -> jugar(np.numero));
            rows.addView(boton);
        }
        // Venimos de "Siguiente nivel" o "Repetir": se empieza directamente si está desbloqueado
        int pendiente = nivelPendiente;
        nivelPendiente = 0;
        for (NivelProgreso np : progreso.niveles) {
            if (np.numero == pendiente && np.desbloqueado) jugar(pendiente);
        }
    }

    static String texto(NivelProgreso np) {
        if (!np.desbloqueado) return "🔒  Nivel " + np.numero + " · " + np.codigo + "\n" + np.escenario + "\nAprueba el nivel anterior";
        String nota = np.mejorNota > 0 ? "Mejor nota: " + np.mejorNota : "Sin jugar";
        return "Nivel " + np.numero + " · " + np.codigo + "   " + estrellas(np.estrellas) + "\n" + np.escenario + "\n" + nota;
    }

    static String estrellas(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < n ? "★" : "☆");
        return sb.toString();
    }

    /** GET /jugadores/{id}/inventario y se pregunta qué ventaja usar en este nivel. */
    void jugar(int numero) {
        Nivel nivel = niveles.get(numero);
        if (nivel == null) return;
        ApiProgress.enqueue(this, ApiClient.api().inventory(playerId), new Callback<List<Inventario>>() {
            @Override public void onResponse(Call<List<Inventario>> call, Response<List<Inventario>> response) {
                List<Inventario> inventario = response.isSuccessful() ? response.body() : null;
                if (inventario == null || inventario.isEmpty()) {
                    Toast.makeText(LevelsActivity.this, "No tienes ventajas: puedes comprarlas en la tienda.", Toast.LENGTH_SHORT).show();
                    empezar(nivel, null);
                } else {
                    elegirVentaja(nivel, inventario);
                }
            }
            @Override public void onFailure(Call<List<Inventario>> call, Throwable t) { empezar(nivel, null); }
        });
    }

    private void elegirVentaja(Nivel nivel, List<Inventario> inventario) {
        CharSequence[] opciones = new CharSequence[inventario.size() + 1];
        opciones[0] = "Sin ventaja";
        for (int i = 0; i < inventario.size(); i++) {
            Inventario item = inventario.get(i);
            opciones[i + 1] = item.nombreObjeto + " (tienes " + item.cantidad + ") · " + GameActivity.descripcionVentaja(item.nombreObjeto);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(nivel.nombre + " · ¿qué ventaja usas?")
                .setItems(opciones, (d, which) -> empezar(nivel, which == 0 ? null : inventario.get(which - 1)))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void empezar(Nivel nivel, Inventario ventaja) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(EXTRA_NIVEL, new Gson().toJson(nivel));
        if (ventaja != null) {
            intent.putExtra(EXTRA_OBJETO, ventaja.objetoId);
            intent.putExtra(EXTRA_VENTAJA, ventaja.nombreObjeto);
        }
        startActivity(intent);
    }

    private void error(String mensaje) {
        rows.removeAllViews();
        rows.addView(Ui.text(this, mensaje));
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
