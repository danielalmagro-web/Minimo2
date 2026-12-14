using UnityEngine;

/// "+12" o "-6" que sube y desaparece donde has cogido algo.
public class TextoFlotante : MonoBehaviour
{
    private TextMesh texto;
    private float vida = 0.8f;

    public static void Crear(Vector3 posicion, string mensaje, Color color)
    {
        var go = new GameObject("Texto flotante");
        go.transform.position = posicion + new Vector3(0, 0.5f, 0);
        var t = go.AddComponent<TextMesh>();
        t.font = Interfaz.Fuente;
        go.GetComponent<MeshRenderer>().material = Interfaz.Fuente.material;
        go.GetComponent<MeshRenderer>().sortingOrder = 50;
        t.text = mensaje;
        t.color = color;
        t.fontSize = 48;
        t.characterSize = 0.1f;
        t.anchor = TextAnchor.MiddleCenter;
        t.fontStyle = FontStyle.Bold;
        go.AddComponent<TextoFlotante>().texto = t;
    }

    void Update()
    {
        vida -= Time.deltaTime;
        transform.position += Vector3.up * 2f * Time.deltaTime;
        var c = texto.color;
        c.a = Mathf.Clamp01(vida / 0.4f);
        texto.color = c;
        if (vida <= 0) Destroy(gameObject);
    }
}
