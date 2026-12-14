using UnityEngine;

/// Crea libros y distracciones en posiciones aleatorias mientras dura la partida.
/// Cuántas cosas caen por segundo y cuántas son distracciones depende del nivel.
public class Spawner : MonoBehaviour
{
    public GameObject libroPrefab;
    public GameObject distraccionPrefab;
    public float anchoX = 7.5f;

    private float siguiente;

    void Update()
    {
        var gm = GameManager.Instance;
        if (gm == null || !gm.EnJuego || Time.time < siguiente) return;
        Nivel nivel = gm.NivelActual;
        siguiente = Time.time + 1f / (float)nivel.itemsPorSegundo;
        bool libro = Random.Range(0, 100) >= nivel.probDistraccion;
        var item = Instantiate(libro ? libroPrefab : distraccionPrefab,
            new Vector3(Random.Range(-anchoX, anchoX), transform.position.y, 0), Quaternion.identity);
        item.SetActive(true);
    }
}
