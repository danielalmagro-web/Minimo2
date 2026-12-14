using UnityEngine;

/// Comunicación con la app de Android cuando el juego va dentro de ella ("Unity as a Library").
/// La app abre el juego con un Intent que lleva el jugador que ha iniciado sesión ("jugadorId")
/// y, al pulsar "Volver a la app", se cierra la pantalla de Unity y se vuelve a la app.
/// En el editor o en el PC no hace nada: se usa el jugadorId del inspector del GameManager.
public static class PuenteAndroid
{
    public const string ExtraJugador = "jugadorId";   // mismo nombre que usa la app de Android

    /// Jugador que envía la app de Android, o 0 si el juego no se ha abierto desde la app.
    public static int JugadorDesdeLaApp()
    {
#if UNITY_ANDROID && !UNITY_EDITOR
        try
        {
            using (var unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer"))
            using (var actividad = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity"))
            using (var intent = actividad.Call<AndroidJavaObject>("getIntent"))
            {
                // La app lo envía como long (SessionStore guarda el id como long)
                return (int)intent.Call<long>("getLongExtra", ExtraJugador, 0L);
            }
        }
        catch (System.Exception e)
        {
            Debug.LogWarning("No se ha podido leer el jugador de la app: " + e.Message);
        }
#endif
        return 0;
    }

    /// true si el juego se ha abierto desde la app de Android (entonces sale el botón "Volver a la app").
    public static bool DentroDeLaApp
    {
        get { return JugadorDesdeLaApp() > 0; }
    }

    /// Cierra la pantalla de Unity y vuelve a la app de Android (al menú del que se ha venido).
    public static void VolverALaApp()
    {
#if UNITY_ANDROID && !UNITY_EDITOR
        using (var unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer"))
        using (var actividad = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity"))
        {
            actividad.Call("finish");
        }
#else
        Debug.Log("Volver a la app: solo hace algo en el móvil, cuando el juego va dentro de la app de Android.");
#endif
    }
}
