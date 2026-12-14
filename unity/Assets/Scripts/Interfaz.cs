using UnityEngine;
using UnityEngine.Events;
using UnityEngine.EventSystems;
using UnityEngine.UI;

/// Ayudas para crear la interfaz (uGUI) desde código: canvas, paneles, textos y botones.
/// Así las pantallas (mapa de niveles, ventajas, resultado) no hay que montarlas a mano en el editor.
public static class Interfaz
{
    private static Font fuente;
    public static Font Fuente
    {
        get
        {
            if (fuente == null) fuente = Resources.GetBuiltinResource<Font>("LegacyRuntime.ttf");
            return fuente;
        }
    }

    public static Canvas CrearCanvas(string nombre, int orden)
    {
        // Sin EventSystem los botones no reciben los clics
        // (con varios dedos a la vez en el móvil). Se usa el módulo del sistema de entrada que tenga el proyecto.
        if (Object.FindFirstObjectByType<EventSystem>() == null)
#if ENABLE_INPUT_SYSTEM
            new GameObject("EventSystem", typeof(EventSystem), typeof(UnityEngine.InputSystem.UI.InputSystemUIInputModule));
#else
            new GameObject("EventSystem", typeof(EventSystem), typeof(StandaloneInputModule));
#endif

        var go = new GameObject(nombre, typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
        var canvas = go.GetComponent<Canvas>();
        canvas.renderMode = RenderMode.ScreenSpaceOverlay;
        canvas.sortingOrder = orden;
        var scaler = go.GetComponent<CanvasScaler>();
        scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
        scaler.referenceResolution = new Vector2(1280, 720);
        scaler.matchWidthOrHeight = 0.5f;
        return canvas;
    }

    /// Panel que ocupa toda la pantalla, con una columna centrada donde se van añadiendo textos y botones.
    public static RectTransform PanelConColumna(Transform padre, Color fondo, float anchoColumna, out RectTransform columna)
    {
        var panel = new GameObject("Panel", typeof(RectTransform), typeof(Image)).GetComponent<RectTransform>();
        panel.SetParent(padre, false);
        panel.anchorMin = Vector2.zero;
        panel.anchorMax = Vector2.one;
        panel.offsetMin = Vector2.zero;
        panel.offsetMax = Vector2.zero;
        panel.GetComponent<Image>().color = fondo;

        columna = new GameObject("Columna", typeof(RectTransform), typeof(VerticalLayoutGroup), typeof(ContentSizeFitter))
            .GetComponent<RectTransform>();
        columna.SetParent(panel, false);
        columna.anchorMin = columna.anchorMax = new Vector2(0.5f, 0.5f);
        columna.pivot = new Vector2(0.5f, 0.5f);
        columna.sizeDelta = new Vector2(anchoColumna, 0);
        var layout = columna.GetComponent<VerticalLayoutGroup>();
        layout.spacing = 12;
        layout.childAlignment = TextAnchor.MiddleCenter;
        layout.childControlWidth = true;
        layout.childControlHeight = true;
        layout.childForceExpandWidth = true;
        layout.childForceExpandHeight = false;
        columna.GetComponent<ContentSizeFitter>().verticalFit = ContentSizeFitter.FitMode.PreferredSize;
        return panel;
    }

    public static Text Texto(Transform padre, string texto, int tamano, Color color, float alto)
    {
        var go = new GameObject("Texto", typeof(RectTransform), typeof(Text), typeof(LayoutElement));
        go.transform.SetParent(padre, false);
        go.GetComponent<LayoutElement>().preferredHeight = alto;
        var t = go.GetComponent<Text>();
        t.font = Fuente;
        t.fontSize = tamano;
        t.color = color;
        t.alignment = TextAnchor.MiddleCenter;
        t.text = texto;
        return t;
    }

    public static Button Boton(Transform padre, string texto, UnityAction accion, float alto, bool activo = true)
    {
        var go = new GameObject("Boton", typeof(RectTransform), typeof(Image), typeof(Button), typeof(LayoutElement));
        go.transform.SetParent(padre, false);
        go.GetComponent<LayoutElement>().preferredHeight = alto;
        go.GetComponent<Image>().color = activo ? new Color(0.95f, 0.95f, 0.98f) : new Color(0.55f, 0.55f, 0.58f);
        var boton = go.GetComponent<Button>();
        boton.interactable = activo;
        if (accion != null) boton.onClick.AddListener(accion);

        var t = Texto(go.transform, texto, 24, activo ? new Color(0.1f, 0.14f, 0.25f) : new Color(0.25f, 0.25f, 0.25f), alto);
        var rt = t.GetComponent<RectTransform>();
        rt.anchorMin = Vector2.zero;
        rt.anchorMax = Vector2.one;
        rt.offsetMin = new Vector2(12, 4);
        rt.offsetMax = new Vector2(-12, -4);
        return boton;
    }

    public static void Vaciar(Transform t)
    {
        for (int i = t.childCount - 1; i >= 0; i--) Object.Destroy(t.GetChild(i).gameObject);
    }

    /// ★ con un 5, ★★ con un 7, ★★★ con un 9
    public static string Estrellas(int n)
    {
        string s = "";
        for (int i = 0; i < 3; i++) s += i < n ? "★" : "☆";
        return s;
    }
}
