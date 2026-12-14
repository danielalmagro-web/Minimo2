package es.examrush.android;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import static es.examrush.android.ApiModels.*;

/**
 * Pantalla final del examen: nota, estrellas y monedas ganadas (lo calcula el backend en POST /partidas).
 * Botones: siguiente nivel (si has aprobado), repetir el nivel o volver al mapa de niveles.
 */
public class ResultActivity extends AppCompatActivity {
    static final String EXTRA_PARTIDA = "partida";      // JSON de la Partida que devuelve la API

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Nivel nivel = new Gson().fromJson(getIntent().getStringExtra(LevelsActivity.EXTRA_NIVEL), Nivel.class);
        Partida partida = new Gson().fromJson(getIntent().getStringExtra(EXTRA_PARTIDA), Partida.class);
        if (nivel == null || partida == null) { finish(); return; }
        boolean aprobado = partida.notaExamen >= nivel.notaMinima;

        LinearLayout page = Ui.page(this);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.addView(Ui.text(this, nivel.nombre + " · " + nivel.escenario));

        TextView estrellas = Ui.text(this, LevelsActivity.estrellas(partida.estrellas));
        estrellas.setTextSize(56);
        estrellas.setTextColor(Color.rgb(230, 170, 0));
        page.addView(estrellas);

        TextView nota = Ui.text(this, "Nota: " + partida.notaExamen + " / 10");
        nota.setTextSize(30);
        page.addView(nota);
        TextView veredicto = Ui.text(this, aprobado ? "✅ ¡Aprobado!" : "❌ Suspendido: necesitas un " + nivel.notaMinima);
        veredicto.setTextColor(aprobado ? Color.rgb(20, 130, 60) : Color.rgb(190, 30, 30));
        page.addView(veredicto);
        page.addView(Ui.text(this, partida.puntuacion + " puntos (un 10 son " + nivel.puntosParaDiez + ")"));
        page.addView(Ui.text(this, "🪙 +" + partida.monedas + " monedas para la tienda"));

        if (aprobado && nivel.numero < 5) {
            var siguiente = Ui.button(this, "Siguiente nivel ▶");
            siguiente.setOnClickListener(v -> abrirMapa(nivel.numero + 1));
            page.addView(siguiente);
        } else if (aprobado) {
            page.addView(Ui.text(this, "🎓 ¡Has aprobado todas las asignaturas!"));
        }
        var repetir = Ui.button(this, "Repetir nivel");
        repetir.setOnClickListener(v -> abrirMapa(nivel.numero));
        page.addView(repetir);
        var mapa = Ui.button(this, "Mapa de niveles");
        mapa.setOnClickListener(v -> abrirMapa(0));
        page.addView(mapa);
        setContentView(page);
    }

    /** Vuelve al mapa de niveles; si jugar > 0, el mapa empieza ese nivel (preguntando la ventaja). */
    private void abrirMapa(int jugar) {
        Intent intent = new Intent(this, LevelsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(LevelsActivity.EXTRA_JUGAR, jugar);
        startActivity(intent);
        finish();
    }
}
