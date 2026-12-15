package es.examrush.android;

import android.app.Activity;
import android.content.Intent;

/**
 * Abre el juego de Unity que va dentro de la app ("Unity as a Library").
 *
 * El módulo de Unity (unityLibrary) solo está si se ha exportado desde Unity con
 * "Exam Rush > Exportar para la app de Android"; por eso la pantalla de Unity se busca por su nombre
 * y la app compila igual sin ella. Al juego se le pasa el jugador que ha iniciado sesión
 * (lo lee PuenteAndroid.cs en Unity) y el juego guarda las partidas en la misma API.
 */
final class UnityLauncher {
    /** Pantalla de Unity (la declara unityLibrary; en el AndroidManifest de la app va en su propio proceso). */
    static final String UNITY_ACTIVITY = "com.unity3d.player.UnityPlayerActivity";
    /** Mismo nombre que PuenteAndroid.ExtraJugador en Unity. */
    static final String EXTRA_JUGADOR = "jugadorId";

    private UnityLauncher() {}

    /** true si esta compilación de la app lleva el juego de Unity. */
    static boolean disponible() {
        try {
            Class.forName(UNITY_ACTIVITY);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /** Abre el juego de Unity con el jugador de la sesión. */
    static void abrir(Activity from, long jugadorId) {
        Intent intent = new Intent();
        intent.setClassName(from, UNITY_ACTIVITY);
        intent.putExtra(EXTRA_JUGADOR, jugadorId);
        from.startActivity(intent);
    }
}
