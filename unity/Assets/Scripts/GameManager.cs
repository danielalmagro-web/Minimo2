using UnityEngine;
using UnityEngine.UI;

/// Controla la partida de un nivel: el recorrido de unos 12 segundos, los puntos, la ventaja elegida
/// y guardar el resultado en la API.
/// Al darle a Play sale el mapa de niveles (PantallaNiveles), cada nivel tiene su fondo (Fondos) y su recorrido
/// fijo (Recorridos) y al acabar sale la pantalla final con la nota, las estrellas y las monedas (PantallaResultado).
/// Libros suman y distracciones restan. Lo que vale cada libro se calcula para que coger casi todos (90 %)
/// sea un 10 con los puntos que pide el nivel en el backend (GET /niveles); una distracción quita medio libro.
/// La velocidad del nivel también viene del backend.
public class GameManager : MonoBehaviour
{
    public static GameManager Instance { get; private set; }

    public ApiClient api;
    public Text textoHud;          // UI > Legacy > Text
    public int jugadorId = 1;      // en el PC, a mano; dentro de la app de Android, el que ha iniciado sesión
    public int objetoId = 0;       // ventaja del inventario elegida en el mapa (0 = ninguna)

    public PlayerController jugador;
    public Recorrido recorrido;
    public Controles controles;
    public CamaraSeguir camara;

    public const float DuracionRecorrido = 12f;
    public const float SegundosCafe = 4f;       // ventaja café: más tiempo
    public const float SegundosApuntes = 4f;    // ventaja apuntes: libros x2 al principio
    public const float VelocidadBase = 7f;      // unidades por segundo con velocidad x1
    const float CuentaAtras = 1.5f;

    public bool EnJuego { get; private set; }
    public Nivel NivelActual { get; private set; }
    public Nivel[] Niveles { get; private set; }

    private int puntos, valorLibro, valorDistraccion;
    private float tiempoRestante, duracionTotal, preparado;
    private bool escudo, apuntes;
    private PantallaNiveles pantallaNiveles;
    private Fondos fondos;
    private PantallaResultado pantallaResultado;

    void Awake()
    {
        Instance = this;
        // Si el juego se abre desde la app de Android, se juega con el jugador que ha iniciado sesión allí
        int desdeLaApp = PuenteAndroid.JugadorDesdeLaApp();
        if (desdeLaApp > 0) jugadorId = desdeLaApp;
        // Las pantallas se crean desde código: no hace falta montarlas en la escena
        pantallaNiveles = GetComponent<PantallaNiveles>();
        if (pantallaNiveles == null) pantallaNiveles = gameObject.AddComponent<PantallaNiveles>();
        fondos = GetComponent<Fondos>();
        if (fondos == null) fondos = gameObject.AddComponent<Fondos>();
        pantallaResultado = GetComponent<PantallaResultado>();
        if (pantallaResultado == null) pantallaResultado = gameObject.AddComponent<PantallaResultado>();
        if (controles == null) controles = GetComponent<Controles>();
        if (controles == null) controles = gameObject.AddComponent<Controles>();
        if (recorrido == null) recorrido = GetComponent<Recorrido>();
        if (recorrido == null) recorrido = gameObject.AddComponent<Recorrido>();
        if (jugador == null) jugador = FindFirstObjectByType<PlayerController>();
        if (camara == null && Camera.main != null) camara = Camera.main.GetComponent<CamaraSeguir>();
        jugador.controles = controles;
        jugador.recorrido = recorrido;
        if (camara != null) camara.objetivo = jugador.transform;
    }

    void Start()
    {
        textoHud.text = "";
        Screen.sleepTimeout = SleepTimeout.NeverSleep;   // en el móvil, que no se apague la pantalla jugando
        StartCoroutine(api.Niveles(niveles =>
        {
            Niveles = niveles;
            fondos.Poner(1);
            recorrido.Construir(niveles[0]);   // de fondo en el mapa
            jugador.Empezar(recorrido.Salida, VelocidadBase);
            if (camara != null) camara.Colocar();
            pantallaNiveles.Mostrar();
        }, error => textoHud.text = "No se pudo cargar los niveles: " + error));
    }

    public void MostrarMapa()
    {
        textoHud.text = "";
        pantallaNiveles.Mostrar();
    }

    /// Siguiente nivel o repetir desde la pantalla final
    public void ElegirNivel(int numero)
    {
        textoHud.text = "";
        pantallaNiveles.Jugar(numero);
    }

    public Nivel BuscarNivel(int numero)
    {
        foreach (var n in Niveles) if (n.numero == numero) return n;
        return Niveles[0];
    }

    /// Empieza un nivel. nombreVentaja: nombre del objeto elegido (café, apuntes o cuaderno) o null.
    public void Jugar(Nivel nivel, int objeto, string nombreVentaja)
    {
        NivelActual = nivel;
        objetoId = objeto;
        fondos.Poner(nivel.numero);
        recorrido.Construir(nivel);
        jugador.Empezar(recorrido.Salida, VelocidadBase * Mathf.Max(1f, (float)nivel.velocidad));
        jugador.Activo = false;
        if (camara != null) camara.Colocar();

        // Lo que vale cada libro: con el 90 % de los libros del recorrido se saca un 10
        valorLibro = Mathf.Max(1, Mathf.CeilToInt(nivel.puntosParaDiez / (recorrido.Libros * 0.9f)));
        valorDistraccion = Mathf.Max(1, valorLibro / 2);

        string v = TipoVentaja(nombreVentaja);
        bool cafe = v == "cafe";
        apuntes = v == "apuntes";
        escudo = v == "escudo";

        duracionTotal = DuracionRecorrido + (cafe ? SegundosCafe : 0);
        tiempoRestante = duracionTotal;
        puntos = 0;
        preparado = CuentaAtras;
        controles.Mostrar(true);
        EnJuego = true;
    }

    /// Qué ventaja da un objeto de la tienda según su nombre: "cafe", "apuntes", "escudo" o null.
    public static string TipoVentaja(string nombreObjeto)
    {
        if (string.IsNullOrEmpty(nombreObjeto)) return null;
        string n = nombreObjeto.ToLower();
        if (n.Contains("caf")) return "cafe";
        if (n.Contains("apuntes")) return "apuntes";
        if (n.Contains("cuaderno")) return "escudo";
        return null;
    }

    void Update()
    {
        if (!EnJuego) return;
        if (preparado > 0)
        {
            preparado -= Time.deltaTime;
            textoHud.text = $"{NivelActual.codigo} · {NivelActual.escenario}\n" + (preparado > 0.5f ? "¿Preparado?" : "¡Corre!");
            if (preparado <= 0) jugador.Activo = true;
            return;
        }
        tiempoRestante -= Time.deltaTime;
        textoHud.text = $"{NivelActual.codigo} · {NivelActual.escenario}   Tiempo: {Mathf.Max(0, tiempoRestante):0.0}   " +
                        $"Nota: {NotaActual():0.0}" + (escudo ? "   [escudo]" : "") + (ApuntesActivos() ? "   [apuntes x2]" : "");
        if (tiempoRestante <= 0) Terminar(false);
    }

    bool ApuntesActivos() { return apuntes && duracionTotal - tiempoRestante < SegundosApuntes; }

    /// La misma cuenta que hace el backend: puntos x 10 / puntos para un 10 (máximo 10)
    float NotaActual()
    {
        if (NivelActual == null || NivelActual.puntosParaDiez <= 0) return 0;
        return Mathf.Min(10f, puntos * 10f / NivelActual.puntosParaDiez);
    }

    /// Libro o distracción recogido. Devuelve false si ha restado nota (el jugador parpadea).
    public bool Recoger(bool esLibro, Vector3 donde)
    {
        if (!EnJuego) return true;
        if (esLibro)
        {
            int p = ApuntesActivos() ? valorLibro * 2 : valorLibro;
            puntos += p;
            TextoFlotante.Crear(donde, "+" + p, new Color(0.3f, 1f, 0.4f));
            return true;
        }
        if (escudo)
        {
            escudo = false;
            TextoFlotante.Crear(donde, "escudo", new Color(0.6f, 0.85f, 1f));
            return true;
        }
        puntos = Mathf.Max(0, puntos - valorDistraccion);
        TextoFlotante.Crear(donde, "-" + valorDistraccion, new Color(1f, 0.35f, 0.3f));
        return false;
    }

    /// El jugador ha llegado a la meta antes de que se acabe el tiempo
    public void LlegarMeta()
    {
        if (EnJuego) Terminar(true);
    }

    void Terminar(bool meta)
    {
        EnJuego = false;
        jugador.Activo = false;
        controles.Mostrar(false);
        int duracion = Mathf.Clamp(Mathf.CeilToInt(duracionTotal - tiempoRestante), 1, 300);
        textoHud.text = (meta ? "¡Meta! " : "¡Se acabó el tiempo! ") + "Guardando partida...";
        StartCoroutine(api.GuardarPartida(jugadorId, NivelActual.numero, puntos, duracion, objetoId,
            p =>
            {
                textoHud.text = "";
                pantallaResultado.Mostrar(NivelActual, p);   // nota, estrellas, monedas y botones
            },
            error => { textoHud.text = $"Puntos: {puntos} · {error}"; Invoke(nameof(MostrarMapa), 3f); }));
    }
}
