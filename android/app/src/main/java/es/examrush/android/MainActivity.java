package es.examrush.android;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Menú principal. Enseña unas opciones u otras según si hay sesión guardada
 * (SharedPreferences, ver SessionStore):
 *  - sin sesión: Registro, Login y Ranking
 *  - con sesión: Jugar (el juego de Unity si la app lo lleva; si no, el mapa de niveles), Tienda, Perfil,
 *    Ranking y Cerrar sesión
 */
public class MainActivity extends AppCompatActivity {

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        mostrarMenu();
    }

    // Al volver del login o de otra pantalla se vuelve a pintar el menú (puede haber cambiado la sesión)
    @Override protected void onResume() {
        super.onResume();
        mostrarMenu();
    }

    private void mostrarMenu() {
        LinearLayout page = Ui.page(this);
        page.addView(Ui.text(this, "Exam Rush · EETAC Edition"));
        if (SessionStore.hasSavedPlayer(this)) {
            page.addView(Ui.text(this, "Hola, " + SessionStore.playerName(this) + "!"));
            if (UnityLauncher.disponible()) {
                // Juego de Unity dentro de la app, con el jugador que ha iniciado sesión
                var jugar = Ui.button(this, "Jugar");
                jugar.setOnClickListener(v -> UnityLauncher.abrir(this, SessionStore.playerId(this)));
                page.addView(jugar);
                addButton(page, "Mapa de niveles (versión Android)", LevelsActivity.class);
            } else {
                addButton(page, "Jugar (mapa de niveles)", LevelsActivity.class);
            }
            addButton(page, "Tienda", StoreActivity.class);
            addButton(page, "Mi perfil e historial", ProfileActivity.class);
            addButton(page, "Ranking", RankingActivity.class);
            var logout = Ui.button(this, "Cerrar sesión");
            logout.setOnClickListener(v -> {
                SessionStore.clear(this);       // borra el jugador guardado en SharedPreferences
                Toast.makeText(this, "Sesión cerrada.", Toast.LENGTH_SHORT).show();
                mostrarMenu();
            });
            page.addView(logout);
        } else {
            addButton(page, "Registro", RegisterActivity.class);
            addButton(page, "Login", LoginActivity.class);
            addButton(page, "Ranking", RankingActivity.class);
        }
        setContentView(page);
    }

    private void addButton(LinearLayout page, String label, Class<?> destino) {
        var button = Ui.button(this, label);
        button.setOnClickListener(v -> startActivity(new Intent(this, destino)));
        page.addView(button);
    }

    /** Vuelve al menú principal cerrando las pantallas que haya encima. */
    static void open(android.app.Activity from) {
        Intent intent = new Intent(from, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        from.startActivity(intent);
        from.finish();
    }
}
