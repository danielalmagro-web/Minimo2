#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

/// Monta automáticamente la escena del juego (menú "Exam Rush > Montar escena").
/// Crea la cámara 2D, el jugador, los prefabs de libro y distracción, el Spawner,
/// el GameManager con el ApiClient y el texto del marcador, y guarda Assets/Scenes/Juego.unity.
/// El mapa de niveles, los fondos y la pantalla final no hace falta montarlos: los crea el GameManager desde código.
public static class MontarEscena
{
    [MenuItem("Exam Rush/Montar escena")]
    public static void Montar()
    {
        CrearCarpeta("Assets", "Scenes");
        CrearCarpeta("Assets", "Prefabs");

        var escena = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
        Sprite cuadrado = AssetDatabase.GetBuiltinExtraResource<Sprite>("UI/Skin/UISprite.psd");

        // Cámara 2D
        var cam = new GameObject("Main Camera");
        cam.tag = "MainCamera";
        var camara = cam.AddComponent<Camera>();
        camara.orthographic = true;
        camara.orthographicSize = 5;
        camara.clearFlags = CameraClearFlags.SolidColor;
        camara.backgroundColor = new Color(0.11f, 0.25f, 0.20f); // verde pizarra
        cam.transform.position = new Vector3(0, 0, -10);

        // Jugador (el estudiante)
        var jugador = CrearSprite("Jugador", cuadrado, new Color(0f, 0.36f, 0.67f), new Vector3(0, -4, 0), new Vector3(5f, 1.6f, 1));
        var rbJugador = jugador.AddComponent<Rigidbody2D>();
        rbJugador.bodyType = RigidbodyType2D.Kinematic;
        jugador.AddComponent<BoxCollider2D>();
        jugador.AddComponent<PlayerController>();

        // Prefabs de lo que cae
        GameObject libro = CrearPrefabItem("Libro", cuadrado, new Color(0.2f, 0.8f, 0.3f), true);
        GameObject distraccion = CrearPrefabItem("Distraccion", cuadrado, new Color(0.9f, 0.25f, 0.25f), false);

        // Spawner arriba
        var spawnerGo = new GameObject("Spawner");
        spawnerGo.transform.position = new Vector3(0, 6, 0);
        var spawner = spawnerGo.AddComponent<Spawner>();
        spawner.libroPrefab = libro;
        spawner.distraccionPrefab = distraccion;

        // Marcador (UI)
        var canvasGo = new GameObject("Canvas", typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
        canvasGo.GetComponent<Canvas>().renderMode = RenderMode.ScreenSpaceOverlay;
        var textoGo = new GameObject("Marcador", typeof(RectTransform), typeof(Text));
        textoGo.transform.SetParent(canvasGo.transform, false);
        var rt = textoGo.GetComponent<RectTransform>();
        rt.anchorMin = new Vector2(0, 1);
        rt.anchorMax = new Vector2(1, 1);
        rt.pivot = new Vector2(0.5f, 1);
        rt.anchoredPosition = new Vector2(0, -10);
        rt.sizeDelta = new Vector2(-20, 60);
        var texto = textoGo.GetComponent<Text>();
        texto.font = Resources.GetBuiltinResource<Font>("LegacyRuntime.ttf");
        texto.fontSize = 28;
        texto.color = Color.white;
        texto.alignment = TextAnchor.UpperCenter;
        texto.text = "Exam Rush";

        // GameManager + ApiClient
        var gmGo = new GameObject("GameManager");
        var api = gmGo.AddComponent<ApiClient>();
        var gm = gmGo.AddComponent<GameManager>();
        gm.api = api;
        gm.textoHud = texto;

        const string ruta = "Assets/Scenes/Juego.unity";
        EditorSceneManager.SaveScene(escena, ruta);
        EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(ruta, true) };
        Selection.activeGameObject = gmGo;
        Debug.Log("Escena de Exam Rush montada en " + ruta + ". Arranca el backend y dale a Play.");
    }

    private static GameObject CrearSprite(string nombre, Sprite sprite, Color color, Vector3 posicion, Vector3 escala)
    {
        var go = new GameObject(nombre);
        var sr = go.AddComponent<SpriteRenderer>();
        sr.sprite = sprite;
        sr.color = color;
        go.transform.position = posicion;
        go.transform.localScale = escala;
        return go;
    }

    private static GameObject CrearPrefabItem(string nombre, Sprite sprite, Color color, bool esLibro)
    {
        var go = CrearSprite(nombre, sprite, color, Vector3.zero, new Vector3(1.8f, 1.8f, 1));
        var col = go.AddComponent<BoxCollider2D>();
        col.isTrigger = true;
        var item = go.AddComponent<FallingItem>();
        item.esLibro = esLibro;
        var prefab = PrefabUtility.SaveAsPrefabAsset(go, "Assets/Prefabs/" + nombre + ".prefab");
        Object.DestroyImmediate(go);
        return prefab;
    }

    private static void CrearCarpeta(string padre, string nombre)
    {
        if (!AssetDatabase.IsValidFolder(padre + "/" + nombre)) AssetDatabase.CreateFolder(padre, nombre);
    }
}
#endif
