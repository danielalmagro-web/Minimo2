using UnityEngine;

/// La cámara sigue al jugador de lado (un poco por delante, para ver lo que viene).
/// La altura no cambia: el suelo siempre se ve en el mismo sitio.
public class CamaraSeguir : MonoBehaviour
{
    public Transform objetivo;
    public float adelanto = 3.5f;
    public float suavizado = 8f;
    public float minX = 6f;

    void LateUpdate()
    {
        if (objetivo == null) return;
        var p = transform.position;
        float x = Mathf.Max(minX, objetivo.position.x + adelanto);
        p.x = Mathf.Lerp(p.x, x, 1f - Mathf.Exp(-suavizado * Time.deltaTime));
        transform.position = p;
    }

    /// Al empezar un nivel la cámara va directa al principio, sin deslizarse
    public void Colocar()
    {
        if (objetivo == null) return;
        var p = transform.position;
        p.x = Mathf.Max(minX, objetivo.position.x + adelanto);
        transform.position = p;
    }
}
