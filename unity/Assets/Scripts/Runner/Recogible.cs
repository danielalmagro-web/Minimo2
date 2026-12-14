using UnityEngine;

/// Libro (suma nota) o distracción (resta nota) colocado en el recorrido. Flota un poco arriba y abajo.
/// El jugador lo recoge al tocarlo (PlayerController.OnTriggerEnter2D).
public class Recogible : MonoBehaviour
{
    public bool esLibro = true;

    private float y0;
    private bool recogido;

    void Start() { y0 = transform.localPosition.y; }

    void Update()
    {
        var p = transform.localPosition;
        p.y = y0 + Mathf.Sin(Time.time * 3f + p.x) * 0.08f;
        transform.localPosition = p;
    }

    /// Devuelve false si ya se había recogido (por si toca dos veces en el mismo frame)
    public bool Recoger()
    {
        if (recogido) return false;
        recogido = true;
        Destroy(gameObject);
        return true;
    }
}
