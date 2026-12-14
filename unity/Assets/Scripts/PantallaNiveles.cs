using System.Collections.Generic;
using UnityEngine;

/// Mapa de niveles: un examen por asignatura (IO, PP, SO, DSA, EA) con sus estrellas y 🔒 si está bloqueado.
/// Al elegir un nivel se pregunta qué ventaja del inventario usar (se gasta al jugar).
/// Datos: GET /jugadores/{id}/progreso y GET /jugadores/{id}/inventario.
public class PantallaNiveles : MonoBehaviour
{
    private GameManager gm;
    private RectTransform panel, columna;

    void Awake()
    {
        gm = GetComponent<GameManager>();
        var canvas = Interfaz.CrearCanvas("CanvasNiveles", 10);
        panel = Interfaz.PanelConColumna(canvas.transform, new Color(0.07f, 0.11f, 0.24f, 0.96f), 640, out columna);
        panel.gameObject.SetActive(false);
    }

    public void Mostrar()
    {
        panel.gameObject.SetActive(true);
        Interfaz.Vaciar(columna);
        Interfaz.Texto(columna, "Cargando niveles...", 28, Color.white, 60);
        StartCoroutine(gm.api.Progreso(gm.jugadorId, Pintar, Error));
    }

    public void Ocultar() { panel.gameObject.SetActive(false); }

    /// Desde la pantalla final ("Siguiente nivel" o "Repetir"): se pregunta la ventaja y se juega.
    public void Jugar(int numero)
    {
        panel.gameObject.SetActive(true);
        Interfaz.Vaciar(columna);
        Interfaz.Texto(columna, "Cargando...", 28, Color.white, 60);
        ElegirVentaja(numero);
    }

    void Pintar(Progreso progreso)
    {
        Interfaz.Vaciar(columna);
        Interfaz.Texto(columna, "Exam Rush · Mapa de niveles", 36, Color.white, 56);
        Interfaz.Texto(columna, "Estrellas: " + progreso.estrellasTotales + " / 15", 24, new Color(1f, 0.8f, 0.2f), 36);
        foreach (var np in progreso.niveles)
        {
            int numero = np.numero;
            string texto = np.desbloqueado
                ? $"Nivel {np.numero} · {np.codigo}  {Interfaz.Estrellas(np.estrellas)}\n{np.escenario} · " +
                  (np.mejorNota > 0 ? "mejor nota " + np.mejorNota : "sin jugar")
                : $"🔒 Nivel {np.numero} · {np.codigo}\n{np.escenario} · aprueba el nivel anterior";
            Interfaz.Boton(columna, texto, () => ElegirVentaja(numero), 76, np.desbloqueado);
        }
        // Dentro de la app de Android: volver al menú de la app (perfil, tienda, ranking...)
        if (PuenteAndroid.DentroDeLaApp)
            Interfaz.Boton(columna, "Volver a la app", PuenteAndroid.VolverALaApp, 56);
    }

    void ElegirVentaja(int numero)
    {
        Nivel nivel = gm.BuscarNivel(numero);
        StartCoroutine(gm.api.Inventario(gm.jugadorId, items =>
        {
            var conUnidades = new List<Inventario>();
            foreach (var i in items) if (i.cantidad > 0) conUnidades.Add(i);
            if (conUnidades.Count == 0) { Empezar(nivel, null); return; }

            Interfaz.Vaciar(columna);
            Interfaz.Texto(columna, nivel.nombre + " · ¿qué ventaja usas?", 32, Color.white, 56);
            Interfaz.Texto(columna, "La ventaja se gasta al jugar el nivel", 20, new Color(0.8f, 0.85f, 1f), 30);
            Interfaz.Boton(columna, "Sin ventaja", () => Empezar(nivel, null), 60);
            foreach (var item in conUnidades)
            {
                var elegido = item;
                Interfaz.Boton(columna, $"{item.nombreObjeto} (tienes {item.cantidad}) · {Descripcion(item.nombreObjeto)}",
                    () => Empezar(nivel, elegido), 60);
            }
            Interfaz.Boton(columna, "Volver al mapa", Mostrar, 50);
        }, error => Empezar(nivel, null)));
    }

    static string Descripcion(string nombreObjeto)
    {
        switch (GameManager.TipoVentaja(nombreObjeto))
        {
            case "cafe": return "+" + GameManager.SegundosCafe + " segundos";
            case "apuntes": return "libros x2 los primeros " + GameManager.SegundosApuntes + " s";
            case "escudo": return "escudo contra una distracción";
            default: return "sin efecto";
        }
    }

    void Empezar(Nivel nivel, Inventario ventaja)
    {
        Ocultar();
        gm.Jugar(nivel, ventaja != null ? ventaja.objetoId : 0, ventaja != null ? ventaja.nombreObjeto : null);
    }

    void Error(string mensaje)
    {
        Interfaz.Vaciar(columna);
        Interfaz.Texto(columna, "No se pudo cargar el mapa de niveles:\n" + mensaje, 24, Color.white, 90);
        Interfaz.Boton(columna, "Reintentar", Mostrar, 56);
        if (PuenteAndroid.DentroDeLaApp)
            Interfaz.Boton(columna, "Volver a la app", PuenteAndroid.VolverALaApp, 56);
    }
}
