#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.Build;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.UI;

/// Monta automáticamente la escena del juego (menú "Exam Rush > Montar escena").
/// Crea la cámara 2D que sigue al jugador, el estudiante, el GameManager con el ApiClient, el recorrido,
/// los botones táctiles y el marcador, y guarda Assets/Scenes/Juego.unity.
/// El mapa de niveles, los fondos, los recorridos y la pantalla final se crean desde código al darle a Play.
/// "Exam Rush > Preparar Android" deja los ajustes para el móvil (horizontal, HTTP permitido, nombre del paquete).
public static class MontarEscena
{
    [MenuItem("Exam Rush/Montar escena")]
    public static void Montar()
    {
        CrearCarpeta("Assets", "Scenes");

        var escena = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);

        // Cámara 2D: el suelo (y = 0) queda abajo y se ve hasta y = 8
        var cam = new GameObject("Main Camera");
        cam.tag = "MainCamera";
        var camara = cam.AddComponent<Camera>();
        camara.orthographic = true;
        camara.orthographicSize = 5;
        camara.clearFlags = CameraClearFlags.SolidColor;
        camara.backgroundColor = new Color(0.11f, 0.25f, 0.20f); // verde pizarra
        cam.transform.position = new Vector3(6, 3, -10);
        var seguir = cam.AddComponent<CamaraSeguir>();

        // Jugador (el estudiante): el dibujo y la física los prepara PlayerController al empezar
        var jugadorGo = new GameObject("Jugador");
        jugadorGo.transform.position = new Vector3(1.5f, 0.05f, 0);
        var jugador = jugadorGo.AddComponent<PlayerController>();

        // Marcador (UI)
        var canvasGo = new GameObject("Canvas", typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
        canvasGo.GetComponent<Canvas>().renderMode = RenderMode.ScreenSpaceOverlay;
        var scaler = canvasGo.GetComponent<CanvasScaler>();
        scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;   // mismo tamaño en el PC y en el móvil
        scaler.referenceResolution = new Vector2(1280, 720);
        scaler.matchWidthOrHeight = 0.5f;
        var textoGo = new GameObject("Marcador", typeof(RectTransform), typeof(Text));
        textoGo.transform.SetParent(canvasGo.transform, false);
        var rt = textoGo.GetComponent<RectTransform>();
        rt.anchorMin = new Vector2(0, 1);
        rt.anchorMax = new Vector2(1, 1);
        rt.pivot = new Vector2(0.5f, 1);
        rt.anchoredPosition = new Vector2(0, -10);
        rt.sizeDelta = new Vector2(-20, 90);
        var texto = textoGo.GetComponent<Text>();
        texto.font = Resources.GetBuiltinResource<Font>("LegacyRuntime.ttf");
        texto.fontSize = 30;
        texto.color = Color.white;
        texto.alignment = TextAnchor.UpperCenter;
        texto.raycastTarget = false;
        texto.text = "Exam Rush";
        textoGo.AddComponent<Shadow>();

        // GameManager + ApiClient + recorrido + botones táctiles
        var gmGo = new GameObject("GameManager");
        var api = gmGo.AddComponent<ApiClient>();
        var recorrido = gmGo.AddComponent<Recorrido>();
        var gm = gmGo.AddComponent<GameManager>();
        gm.api = api;
        gm.textoHud = texto;
        gm.jugador = jugador;
        gm.recorrido = recorrido;
        gm.camara = seguir;
        seguir.objetivo = jugadorGo.transform;

        const string ruta = "Assets/Scenes/Juego.unity";
        EditorSceneManager.SaveScene(escena, ruta);
        EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(ruta, true) };
        PrepararAndroid();
        Selection.activeGameObject = gmGo;
        Debug.Log("Escena de Exam Rush montada en " + ruta + ". Arranca el backend y dale a Play.");
    }

    /// Ajustes para el móvil: siempre en horizontal, permitir la API por http (el backend no tiene https)
    /// y un nombre de paquete para poder instalar el .apk.
    [MenuItem("Exam Rush/Preparar Android")]
    public static void PrepararAndroid()
    {
        PlayerSettings.companyName = "EETAC DSA";
        PlayerSettings.productName = "Exam Rush";
        PlayerSettings.SetApplicationIdentifier(NamedBuildTarget.Android, "edu.upc.dsa.examrush");
        PlayerSettings.defaultInterfaceOrientation = UIOrientation.AutoRotation;
        PlayerSettings.allowedAutorotateToPortrait = false;
        PlayerSettings.allowedAutorotateToPortraitUpsideDown = false;
        PlayerSettings.allowedAutorotateToLandscapeLeft = true;
        PlayerSettings.allowedAutorotateToLandscapeRight = true;
        PlayerSettings.insecureHttpOption = InsecureHttpOption.AlwaysAllowed;
        Debug.Log("Ajustes de Android listos: horizontal, HTTP permitido y paquete edu.upc.dsa.examrush. " +
                  "Recuerda poner en el ApiClient la IP del ordenador donde corre el backend (urlMovil).");
    }

    private static void CrearCarpeta(string padre, string nombre)
    {
        if (!AssetDatabase.IsValidFolder(padre + "/" + nombre)) AssetDatabase.CreateFolder(padre, nombre);
    }
}
#endif
