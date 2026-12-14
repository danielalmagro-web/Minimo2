using UnityEngine;
using UnityEngine.UI;

/// Controla la partida de un nivel: tiempo, puntos, ventaja elegida y guardar el resultado en la API.
/// Al darle a Play sale el mapa de niveles (PantallaNiveles), cada nivel tiene su fondo (Fondos)
/// y al acabar sale la pantalla final con la nota, las estrellas y las monedas (PantallaResultado).
/// Mismas reglas que Android: libros +10, distracciones -5, y la dificultad de cada nivel viene
/// del backend (GET /niveles): duración, cuántas cosas caen, % de distracciones y velocidad.
public class GameManager : MonoBehaviour
{
    public static GameManager Instance { get; private set; }

    public ApiClient api;
    public Text textoHud;          // UI > Legacy > Text
    public int jugadorId = 1;      // de momento a mano; más adelante saldrá del login
    public int objetoId = 0;       // ventaja del inventario elegida en el mapa (0 = ninguna)

    // Dentro de la partida todo cae cada vez más rápido: al final, un 50 % más
    public const float Aceleracion = 0.5f;

    public bool EnJuego { get; private set; }
    public Nivel NivelActual { get; private set; }
    public Nivel[] Niveles { get; private set; }

    private int puntos;
    private float tiempoRestante;
    private int duracionTotal;
    private bool escudo, apuntes;
    private PantallaNiveles pantallaNiveles;
    private Fondos fondos;
    private PantallaResultado pantallaResultado;

    void Awake()
    {
        Instance = this;
        // Las pantallas se crean desde código: no hace falta montarlas en la escena
        pantallaNiveles = GetComponent<PantallaNiveles>();
        if (pantallaNiveles == null) pantallaNiveles = gameObject.AddComponent<PantallaNiveles>();
        fondos = GetComponent<Fondos>();
        if (fondos == null) fondos = gameObject.AddComponent<Fondos>();
        pantallaResultado = GetComponent<PantallaResultado>();
        if (pantallaResultado == null) pantallaResultado = gameObject.AddComponent<PantallaResultado>();
    }

    void Start()
    {
        textoHud.text = "";
        StartCoroutine(api.Niveles(niveles =>
        {
            Niveles = niveles;
            fondos.Poner(1);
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
        // Lo que aún estuviera cayendo de la partida anterior se borra
        foreach (var f in FindObjectsByType<FallingItem>(FindObjectsSortMode.None)) Destroy(f.gameObject);

        string v = TipoVentaja(nombreVentaja);
        bool cafe = v == "cafe";
        apuntes = v == "apuntes";
        escudo = v == "escudo";

        duracionTotal = nivel.duracionSegundos + (cafe ? 10 : 0);
        tiempoRestante = duracionTotal;
        puntos = 0;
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

    /// Velocidad de caída: la del nivel, y va subiendo durante la partida.
    public float VelocidadActual()
    {
        if (NivelActual == null) return 1f;
        float transcurrido = duracionTotal > 0 ? 1f - tiempoRestante / duracionTotal : 0f;
        return (float)NivelActual.velocidad * (1f + Aceleracion * transcurrido);
    }

    void Update()
    {
        if (!EnJuego) return;
        tiempoRestante -= Time.deltaTime;
        textoHud.text = $"{NivelActual.codigo} · {NivelActual.escenario}   Tiempo: {Mathf.CeilToInt(tiempoRestante)}   " +
                        $"Puntos: {puntos} / {NivelActual.puntosParaDiez}" + (escudo ? "   [escudo]" : "");
        if (tiempoRestante <= 0) Terminar();
    }

    public void Recoger(bool esLibro)
    {
        if (!EnJuego) return;
        bool apuntesActivos = apuntes && duracionTotal - tiempoRestante < 10;
        if (esLibro) puntos += apuntesActivos ? 20 : 10;
        else if (escudo) escudo = false;
        else puntos = Mathf.Max(0, puntos - 5);
    }

    void Terminar()
    {
        EnJuego = false;
        textoHud.text = "Guardando partida...";
        StartCoroutine(api.GuardarPartida(jugadorId, NivelActual.numero, puntos, duracionTotal, objetoId,
            p =>
            {
                textoHud.text = "";
                pantallaResultado.Mostrar(NivelActual, p);   // nota, estrellas, monedas y botones
            },
            error => { textoHud.text = $"Puntos: {puntos} · {error}"; Invoke(nameof(MostrarMapa), 3f); }));
    }
}
