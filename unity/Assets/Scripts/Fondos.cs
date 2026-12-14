using UnityEngine;

/// Fondo de cada nivel hecho con rectángulos de colores (sin imágenes):
///  1 IO -> mesa de ping pong · 2 PP -> cafetería · 3 SO -> biblioteca · 4 DSA -> pasillo · 5 EA -> aula de examen
/// La cámara es ortográfica de tamaño 5: se ve de y = -5 a y = 5 y de x = -9 a x = 9 aproximadamente.
/// En el runner la cámara se mueve con el jugador, así que el fondo va pegado a la cámara (es el decorado
/// del fondo) y lo que pasa por delante es el recorrido. Lleva un velo oscuro para que se vea bien el recorrido.
public class Fondos : MonoBehaviour
{
    private Transform fondo;
    private static Sprite cuadrado;

    public void Poner(int nivel)
    {
        if (fondo != null) Destroy(fondo.gameObject);
        fondo = new GameObject("Fondo nivel " + nivel).transform;
        switch (nivel)
        {
            case 1: PingPong(); break;
            case 2: Cafeteria(); break;
            case 3: Biblioteca(); break;
            case 4: Pasillo(); break;
            default: AulaExamen(); break;
        }
        Rect(0, 0, 40, 12, new Color(0, 0, 0, 0.35f), 50);   // velo: el fondo queda detrás, el recorrido delante
        if (Camera.main != null)
        {
            fondo.SetParent(Camera.main.transform, false);
            fondo.localPosition = new Vector3(0, 0, 10);
        }
    }

    void Fondo(Color color)
    {
        if (Camera.main != null) Camera.main.backgroundColor = color;
    }

    void Rect(float x, float y, float ancho, float alto, Color color, int orden = 0)
    {
        if (cuadrado == null)
            cuadrado = Sprite.Create(Texture2D.whiteTexture, new Rect(0, 0, 4, 4), new Vector2(0.5f, 0.5f), 4);
        var go = new GameObject("rect", typeof(SpriteRenderer));
        go.transform.SetParent(fondo, false);
        go.transform.position = new Vector3(x, y, 5);
        go.transform.localScale = new Vector3(ancho, alto, 1);
        var sr = go.GetComponent<SpriteRenderer>();
        sr.sprite = cuadrado;
        sr.color = color;
        sr.sortingOrder = -100 + orden;   // siempre detrás del jugador y de lo que cae
    }

    static Color C(int r, int g, int b) { return new Color(r / 255f, g / 255f, b / 255f); }

    void PingPong()
    {
        Fondo(C(70, 74, 82));
        Rect(0, 0.6f, 15, 8, C(16, 82, 150));                 // la mesa
        Rect(0, 4.6f, 15, 0.12f, Color.white, 1);              // bordes blancos
        Rect(0, -3.4f, 15, 0.12f, Color.white, 1);
        Rect(-7.5f, 0.6f, 0.12f, 8, Color.white, 1);
        Rect(7.5f, 0.6f, 0.12f, 8, Color.white, 1);
        Rect(0, 0.6f, 15, 0.06f, Color.white, 1);              // línea central
        Rect(0, 0.6f, 0.25f, 8.6f, C(30, 30, 30), 2);          // la red
        Rect(4f, 3f, 0.35f, 0.35f, C(255, 140, 0), 3);         // pelota
    }

    void Cafeteria()
    {
        Fondo(C(214, 176, 134));
        Rect(0, 3.2f, 18, 1.2f, C(120, 72, 40));               // barra
        for (int i = 0; i < 3; i++) Rect(-5 + i * 5, 4.3f, 1.2f, 1f, C(60, 60, 60), 1);   // cafeteras
        for (int f = 0; f < 2; f++)
            for (int c = 0; c < 3; c++)
            {
                Rect(-5.5f + c * 5.5f, 0.8f - f * 2.6f, 2.6f, 1.4f, C(245, 240, 230), 1);  // mesas
                Rect(-5.5f + c * 5.5f, 0.8f - f * 2.6f, 0.4f, 0.4f, C(110, 60, 30), 2);    // tazas
            }
        Rect(0, -4.7f, 18, 0.8f, C(160, 110, 70));             // suelo
    }

    void Biblioteca()
    {
        Fondo(C(92, 58, 34));
        Color[] colores = { C(180, 40, 40), C(40, 110, 60), C(30, 70, 140), C(200, 160, 40), C(120, 60, 130) };
        for (int e = 0; e < 4; e++)
        {
            float baseY = 3.6f - e * 2.3f;
            Rect(0, baseY, 18, 0.18f, C(60, 36, 20), 1);       // balda
            float x = -8.6f;
            int i = e;
            while (x < 8.6f)
            {
                float ancho = 0.35f + (i * 7 % 5) * 0.08f, alto = 1.2f + (i * 3 % 4) * 0.15f;
                Rect(x + ancho / 2, baseY + alto / 2 + 0.09f, ancho, alto, colores[i % colores.Length], 2);
                x += ancho + 0.08f;
                i++;
            }
        }
    }

    void Pasillo()
    {
        Fondo(C(225, 225, 215));
        Rect(0, -3f, 18, 4, C(150, 150, 140));                 // suelo
        Rect(0, 0.6f, 2.6f, 3.4f, C(120, 80, 40), 1);          // puerta del aula
        Rect(0, 1.8f, 1.6f, 0.5f, C(255, 230, 120), 2);        // cartel
        for (int i = 0; i < 4; i++)                            // taquillas a los dos lados
        {
            Rect(-8.2f + i * 1.3f, 0.8f, 1.1f, 5.5f - i * 0.4f, C(60, 120, 170), 1);
            Rect(8.2f - i * 1.3f, 0.8f, 1.1f, 5.5f - i * 0.4f, C(60, 120, 170), 1);
        }
    }

    void AulaExamen()
    {
        Fondo(C(236, 230, 214));
        Rect(0, 3.6f, 14, 2.2f, C(28, 64, 52));                // pizarra
        Rect(0, 3.6f, 6, 0.15f, new Color(1, 1, 1, 0.8f), 1);  // "EXAMEN" escrito con tiza
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 4; c++)
                Rect(-6 + c * 4, 1.2f - f * 1.8f, 2.6f, 0.9f, C(170, 120, 70), 1);   // mesas
        Rect(0, -4.7f, 18, 0.8f, C(140, 100, 60));             // suelo
    }
}
