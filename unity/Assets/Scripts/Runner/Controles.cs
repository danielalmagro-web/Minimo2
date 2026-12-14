using UnityEngine;
using UnityEngine.UI;
#if ENABLE_INPUT_SYSTEM
using UnityEngine.InputSystem;
#endif

/// Controles del corredor: cuatro botones en pantalla para el móvil (atrás, adelante, saltar y agacharse)
/// y, para probar en el ordenador, el teclado (flechas o A/D, espacio/W para saltar, S/flecha abajo para agacharse).
/// Los botones solo se ven durante la partida.
public class Controles : MonoBehaviour
{
    public bool Atras { get; private set; }
    public bool Adelante { get; private set; }
    public bool Salto { get; private set; }       // mantenido: salto más alto
    public bool Agacharse { get; private set; }

    private bool saltoPendiente;
    private GameObject canvas;
    private BotonTactil bAtras, bAdelante, bSalto, bAgachar;

    void Awake()
    {
        var c = Interfaz.CrearCanvas("CanvasControles", 5);
        canvas = c.gameObject;
        // Coordenadas en la resolución de referencia (1280 x 720), desde las esquinas de abajo
        bAtras = Crear(c.transform, "◄", new Vector2(0, 0), new Vector2(130, 120), 160);
        bAdelante = Crear(c.transform, "►", new Vector2(0, 0), new Vector2(310, 120), 160);
        bAgachar = Crear(c.transform, "▼", new Vector2(1, 0), new Vector2(-330, 110), 150);
        bSalto = Crear(c.transform, "▲", new Vector2(1, 0), new Vector2(-140, 140), 190);
        Mostrar(false);
    }

    public void Mostrar(bool visible)
    {
        canvas.SetActive(visible);
        if (!visible) { Atras = Adelante = Salto = Agacharse = false; saltoPendiente = false; }
    }

    /// true una vez por cada vez que se pulsa saltar
    public bool ConsumirSalto()
    {
        bool s = saltoPendiente;
        saltoPendiente = false;
        return s;
    }

    void Update()
    {
        Atras = bAtras.Pulsado || Tecla(0);
        Adelante = bAdelante.Pulsado || Tecla(1);
        bool salto = bSalto.Pulsado || Tecla(2);
        if (salto && !Salto) saltoPendiente = true;
        Salto = salto;
        Agacharse = bAgachar.Pulsado || Tecla(3);
    }

    /// 0 atrás · 1 adelante · 2 saltar · 3 agacharse
    static bool Tecla(int accion)
    {
#if ENABLE_INPUT_SYSTEM
        var k = Keyboard.current;
        if (k == null) return false;
        switch (accion)
        {
            case 0: return k.leftArrowKey.isPressed || k.aKey.isPressed;
            case 1: return k.rightArrowKey.isPressed || k.dKey.isPressed;
            case 2: return k.spaceKey.isPressed || k.upArrowKey.isPressed || k.wKey.isPressed;
            default: return k.downArrowKey.isPressed || k.sKey.isPressed;
        }
#elif ENABLE_LEGACY_INPUT_MANAGER
        switch (accion)
        {
            case 0: return Input.GetKey(KeyCode.LeftArrow) || Input.GetKey(KeyCode.A);
            case 1: return Input.GetKey(KeyCode.RightArrow) || Input.GetKey(KeyCode.D);
            case 2: return Input.GetKey(KeyCode.Space) || Input.GetKey(KeyCode.UpArrow) || Input.GetKey(KeyCode.W);
            default: return Input.GetKey(KeyCode.DownArrow) || Input.GetKey(KeyCode.S);
        }
#else
        return false;
#endif
    }

    static BotonTactil Crear(Transform padre, string simbolo, Vector2 esquina, Vector2 posicion, float tamano)
    {
        var go = new GameObject("Boton " + simbolo, typeof(RectTransform), typeof(Image));
        go.transform.SetParent(padre, false);
        var rt = go.GetComponent<RectTransform>();
        rt.anchorMin = rt.anchorMax = esquina;
        rt.pivot = new Vector2(0.5f, 0.5f);
        rt.anchoredPosition = posicion;
        rt.sizeDelta = new Vector2(tamano, tamano);
        go.GetComponent<Image>().color = new Color(1f, 1f, 1f, 0.28f);

        var t = Interfaz.Texto(go.transform, simbolo, (int)(tamano * 0.45f), new Color(1f, 1f, 1f, 0.9f), tamano);
        t.raycastTarget = false;
        var trt = t.GetComponent<RectTransform>();
        trt.anchorMin = Vector2.zero;
        trt.anchorMax = Vector2.one;
        trt.offsetMin = trt.offsetMax = Vector2.zero;
        return go.AddComponent<BotonTactil>();
    }
}
