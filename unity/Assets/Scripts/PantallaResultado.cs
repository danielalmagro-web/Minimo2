using UnityEngine;

/// Pantalla final del examen: nota, estrellas y monedas ganadas (lo calcula el backend en POST /partidas).
/// Botones: siguiente nivel (si has aprobado), repetir el nivel o volver al mapa de niveles.
public class PantallaResultado : MonoBehaviour
{
    private GameManager gm;
    private RectTransform panel, columna;

    void Awake()
    {
        gm = GetComponent<GameManager>();
        var canvas = Interfaz.CrearCanvas("CanvasResultado", 20);
        panel = Interfaz.PanelConColumna(canvas.transform, new Color(0.05f, 0.08f, 0.18f, 0.95f), 600, out columna);
        panel.gameObject.SetActive(false);
    }

    public void Mostrar(Nivel nivel, Partida partida)
    {
        bool aprobado = partida.notaExamen >= nivel.notaMinima;
        panel.gameObject.SetActive(true);
        Interfaz.Vaciar(columna);
        Interfaz.Texto(columna, nivel.nombre + " · " + nivel.escenario, 30, Color.white, 50);
        Interfaz.Texto(columna, Interfaz.Estrellas(partida.estrellas), 72, new Color(1f, 0.75f, 0.1f), 90);
        Interfaz.Texto(columna, "Nota: " + partida.notaExamen + " / 10", 40, Color.white, 56);
        Interfaz.Texto(columna, aprobado ? "¡Aprobado!" : "Suspendido: necesitas un " + nivel.notaMinima, 28,
            aprobado ? new Color(0.4f, 0.9f, 0.5f) : new Color(1f, 0.45f, 0.45f), 40);
        Interfaz.Texto(columna, partida.puntuacion + " puntos (un 10 son " + nivel.puntosParaDiez + ")", 22,
            new Color(0.8f, 0.85f, 1f), 32);
        Interfaz.Texto(columna, "+" + partida.monedas + " monedas para la tienda", 26, new Color(1f, 0.85f, 0.3f), 40);

        if (aprobado && nivel.numero < gm.Niveles.Length)
            Interfaz.Boton(columna, "Siguiente nivel", () => Jugar(nivel.numero + 1), 60);
        else if (aprobado)
            Interfaz.Texto(columna, "¡Has aprobado todas las asignaturas!", 26, Color.white, 40);
        Interfaz.Boton(columna, "Repetir nivel", () => Jugar(nivel.numero), 60);
        Interfaz.Boton(columna, "Mapa de niveles", () => { Ocultar(); gm.MostrarMapa(); }, 60);
    }

    void Jugar(int numero)
    {
        Ocultar();
        gm.ElegirNivel(numero);
    }

    void Ocultar() { panel.gameObject.SetActive(false); }
}
