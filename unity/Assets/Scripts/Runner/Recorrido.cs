using System.Collections.Generic;
using UnityEngine;

/// Construye el recorrido de un nivel a partir de su mapa de texto (Recorridos.cs):
/// suelo con huecos, obstáculos con colisión, libros y distracciones para recoger, y la meta.
/// El suelo está en y = 0 y el jugador empieza en x = 1,5.
public class Recorrido : MonoBehaviour
{
    /// Lo que mide cada letra del mapa con velocidad x1
    public const float AnchoLetra = 1.5f;
    const float Inicio = 4f;           // x donde empieza la primera letra
    const float ProfundidadSuelo = 3f;

    public int Libros { get; private set; }
    public float MetaX { get; private set; }
    public float FinX { get; private set; }
    public Vector2 Salida { get { return new Vector2(1.5f, 0.05f); } }

    private Transform raiz;
    private readonly List<Vector2> huecos = new List<Vector2>();   // (desde, hasta) en x

    // Colores de cada nivel: suelo, obstáculos y detalle
    static readonly Color[] ColorSuelo =
    {
        Dibujo.C(52, 120, 70), Dibujo.C(150, 100, 60), Dibujo.C(95, 60, 35), Dibujo.C(120, 120, 112), Dibujo.C(130, 92, 55)
    };
    static readonly Color[] ColorObstaculo =
    {
        Dibujo.C(230, 120, 30), Dibujo.C(200, 60, 50), Dibujo.C(70, 50, 120), Dibujo.C(50, 110, 165), Dibujo.C(70, 70, 75)
    };

    public void Construir(Nivel nivel)
    {
        Borrar();
        raiz = new GameObject("Recorrido " + nivel.codigo).transform;
        huecos.Clear();
        Libros = 0;

        string mapa = Recorridos.De(nivel.numero);
        int n = Mathf.Clamp(nivel.numero - 1, 0, ColorSuelo.Length - 1);
        Color suelo = ColorSuelo[n], obstaculo = ColorObstaculo[n];

        // A más velocidad, todo está más separado: el recorrido dura lo mismo pero hay que reaccionar antes
        float ancho = AnchoLetra * Mathf.Max(1f, (float)nivel.velocidad);
        MetaX = Inicio + mapa.Length * ancho + 2f;
        FinX = MetaX + 12f;

        // Suelo por tramos, cortado donde hay huecos
        float desde = -14f;
        for (int i = 0; i < mapa.Length; i++)
        {
            if (mapa[i] != '_') continue;
            float x = Inicio + i * ancho;
            if (x > desde) Suelo(desde, x, suelo);
            int j = i;
            while (j + 1 < mapa.Length && mapa[j + 1] == '_') j++;
            float hasta = Inicio + (j + 1) * ancho;
            huecos.Add(new Vector2(x, hasta));
            desde = hasta;
            i = j;
        }
        Suelo(desde, FinX + 14f, suelo);

        // Pared invisible al principio para no salirse por la izquierda
        var pared = new GameObject("Pared", typeof(BoxCollider2D));
        pared.transform.SetParent(raiz, false);
        pared.transform.localPosition = new Vector3(-0.5f, 5f, 0);
        pared.GetComponent<BoxCollider2D>().size = new Vector2(1f, 14f);

        for (int i = 0; i < mapa.Length; i++)
        {
            float cx = Inicio + (i + 0.5f) * ancho;
            switch (mapa[i])
            {
                case 'L': Objeto(cx, 1.4f, true); break;
                case 'D': Objeto(cx, 1.4f, false); break;
                case 'd': Objeto(cx, 0.45f, false); break;
                case 'v':
                    Obstaculo(cx, 0f, 1.2f, 1.0f, obstaculo);
                    Objeto(cx, 1.9f, true);
                    break;
                case 'A':
                    Obstaculo(cx, 0f, 1.2f, 1.9f, obstaculo);
                    Objeto(cx, 2.8f, true);
                    break;
                case 'T':
                    Colgante(cx, obstaculo);
                    Objeto(cx, 0.45f, true);
                    break;
                case 'p':
                case 'q':
                    Plataforma(cx, ancho, obstaculo);
                    Objeto(cx, 3.1f, mapa[i] == 'p');
                    break;
            }
        }
        Meta(MetaX, obstaculo);
    }

    public void Borrar()
    {
        if (raiz != null) Destroy(raiz.gameObject);
        raiz = null;
    }

    /// Dónde vuelve el jugador si cae por un hueco: justo antes del hueco
    public Vector2 Reaparicion(float x)
    {
        foreach (var h in huecos)
            if (x >= h.x - 1f && x <= h.y + 1f) return new Vector2(h.x - 1.2f, 0.05f);
        return Salida;
    }

    // ---------- piezas ----------

    void Suelo(float x0, float x1, Color color)
    {
        if (x1 - x0 < 0.05f) return;
        var tierra = Dibujo.Rect(raiz, "Suelo", (x0 + x1) / 2, -ProfundidadSuelo / 2, x1 - x0, ProfundidadSuelo,
            Dibujo.Oscurecer(color, 0.7f), 0);
        tierra.gameObject.AddComponent<BoxCollider2D>();
        // Baldosas de dos tonos arriba: así se nota que avanzas
        int k = 0;
        for (float x = x0; x < x1; x += 1f, k++)
        {
            float a = Mathf.Min(1f, x1 - x);
            Dibujo.Rect(raiz, "Baldosa", x + a / 2, -0.2f, a, 0.4f, k % 2 == 0 ? color : Dibujo.Oscurecer(color, 0.88f), 1);
        }
    }

    void Obstaculo(float cx, float base_, float ancho, float alto, Color color)
    {
        var cuerpo = Dibujo.Rect(raiz, "Obstaculo", cx, base_ + alto / 2, ancho, alto, color, 2);
        cuerpo.gameObject.AddComponent<BoxCollider2D>();
        Dibujo.Rect(raiz, "Borde", cx, base_ + alto - 0.08f, ancho, 0.16f, Dibujo.Oscurecer(color, 1.25f), 3);
        Dibujo.Rect(raiz, "Sombra", cx, base_ + 0.06f, ancho, 0.12f, Dibujo.Oscurecer(color, 0.6f), 3);
    }

    /// Cartel colgado del techo: por debajo solo se pasa agachado
    void Colgante(float cx, Color color)
    {
        const float abajo = 1.05f, arriba = 9f;
        var cuerpo = Dibujo.Rect(raiz, "Colgante", cx, (abajo + arriba) / 2, 1.3f, arriba - abajo, Dibujo.Oscurecer(color, 0.8f), 2);
        cuerpo.gameObject.AddComponent<BoxCollider2D>();
        Dibujo.Rect(raiz, "Cartel", cx, abajo + 0.45f, 1.3f, 0.9f, new Color(1f, 0.85f, 0.25f), 3);
        Dibujo.Rect(raiz, "Aviso", cx, abajo + 0.45f, 0.8f, 0.15f, Dibujo.C(40, 40, 40), 4);
    }

    void Plataforma(float cx, float ancho, Color color)
    {
        var p = Dibujo.Rect(raiz, "Plataforma", cx, 2.2f, ancho, 0.4f, Dibujo.Oscurecer(color, 1.15f), 2);
        p.gameObject.AddComponent<BoxCollider2D>();
    }

    void Objeto(float x, float y, bool esLibro)
    {
        if (esLibro) Libros++;
        var go = new GameObject(esLibro ? "Libro" : "Distraccion");
        go.transform.SetParent(raiz, false);
        go.transform.localPosition = new Vector3(x, y, 0);
        var col = go.AddComponent<CircleCollider2D>();
        col.isTrigger = true;
        col.radius = 0.38f;
        var r = go.AddComponent<Recogible>();
        r.esLibro = esLibro;
        if (esLibro)
        {
            // Libro: tapa de color, páginas blancas y lomo
            Dibujo.Rect(go.transform, "Tapa", 0, 0, 0.6f, 0.75f, Dibujo.C(40, 170, 80), 6);
            Dibujo.Rect(go.transform, "Paginas", 0.06f, 0, 0.42f, 0.62f, Color.white, 7);
            Dibujo.Rect(go.transform, "Lomo", -0.24f, 0, 0.12f, 0.75f, Dibujo.C(25, 120, 55), 8);
        }
        else
        {
            // Distracción: un móvil con la pantalla roja de notificaciones
            Dibujo.Rect(go.transform, "Movil", 0, 0, 0.46f, 0.8f, Dibujo.C(30, 30, 35), 6);
            Dibujo.Rect(go.transform, "Pantalla", 0, 0.03f, 0.36f, 0.6f, Dibujo.C(225, 50, 50), 7);
            Dibujo.Rect(go.transform, "Aviso", 0.16f, 0.32f, 0.16f, 0.16f, Color.white, 8);
        }
    }

    void Meta(float x, Color color)
    {
        Dibujo.Rect(raiz, "Mastil", x, 2.2f, 0.15f, 4.4f, Color.white, 2);
        Dibujo.Rect(raiz, "Bandera", x + 0.65f, 3.9f, 1.2f, 0.8f, color, 3);
        Dibujo.Rect(raiz, "Puerta", x + 3.5f, 1.6f, 2.2f, 3.2f, Dibujo.C(110, 75, 40), 1);
        Dibujo.Rect(raiz, "Cartel puerta", x + 3.5f, 3.5f, 2.2f, 0.5f, new Color(1f, 0.9f, 0.4f), 2);
        var meta = new GameObject("Meta", typeof(BoxCollider2D));
        meta.transform.SetParent(raiz, false);
        meta.transform.localPosition = new Vector3(x, 3f, 0);
        var col = meta.GetComponent<BoxCollider2D>();
        col.isTrigger = true;
        col.size = new Vector2(0.6f, 8f);
    }
}
