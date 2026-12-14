using UnityEngine;

/// Ayudas para dibujar con rectángulos de colores (sin imágenes), como hace Fondos.
/// Sirve para el suelo, los obstáculos, los libros y el estudiante hasta que tengamos sprites de verdad.
public static class Dibujo
{
    private static Sprite cuadrado;

    /// Sprite blanco de 1 x 1 unidades: se escala y se le pone color
    public static Sprite Cuadrado
    {
        get
        {
            if (cuadrado == null)
                cuadrado = Sprite.Create(Texture2D.whiteTexture, new Rect(0, 0, 4, 4), new Vector2(0.5f, 0.5f), 4);
            return cuadrado;
        }
    }

    /// Rectángulo centrado en (x, y) dentro de padre (posición local)
    public static SpriteRenderer Rect(Transform padre, string nombre, float x, float y, float ancho, float alto,
                                      Color color, int orden)
    {
        var go = new GameObject(nombre, typeof(SpriteRenderer));
        go.transform.SetParent(padre, false);
        go.transform.localPosition = new Vector3(x, y, 0);
        go.transform.localScale = new Vector3(ancho, alto, 1);
        var sr = go.GetComponent<SpriteRenderer>();
        sr.sprite = Cuadrado;
        sr.color = color;
        sr.sortingOrder = orden;
        return sr;
    }

    public static Color C(int r, int g, int b) { return new Color(r / 255f, g / 255f, b / 255f); }

    public static Color Oscurecer(Color c, float f) { return new Color(c.r * f, c.g * f, c.b * f, c.a); }
}
