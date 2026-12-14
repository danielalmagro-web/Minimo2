using UnityEngine;

/// Libro (+10) o distracción (-5) que cae desde arriba.
/// La velocidad depende del nivel y sube durante la partida (GameManager.VelocidadActual).
public class FallingItem : MonoBehaviour
{
    public bool esLibro = true;
    public float velocidad = 3f;   // velocidad base (nivel x1)

    void Update()
    {
        float multiplicador = GameManager.Instance != null ? GameManager.Instance.VelocidadActual() : 1f;
        transform.Translate(Vector3.down * velocidad * multiplicador * Time.deltaTime);
        if (transform.position.y < -6f) Destroy(gameObject);
    }
}
