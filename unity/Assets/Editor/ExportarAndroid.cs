#if UNITY_EDITOR
using System.IO;
using System.Linq;
using System.Text.RegularExpressions;
using UnityEditor;
using UnityEditor.Build;
using UnityEngine;

/// Exporta el juego como librería de Android ("Unity as a Library") para meterlo dentro de la app de Android:
/// menú "Exam Rush > Exportar para la app de Android".
///
/// Genera unity/Builds/AndroidLibrary/ (no se sube a GitHub: ocupa mucho). Dentro está el módulo unityLibrary,
/// que android/settings.gradle incluye automáticamente si existe. Después: abrir android/ en Android Studio y ▶.
/// Cada vez que se cambie algo en Unity hay que volver a exportar.
///
/// Hace falta el módulo "Android Build Support" de Unity (Unity Hub > Instalaciones > ⚙ > Añadir módulos).
public static class ExportarAndroid
{
    const string CarpetaExport = "Builds/AndroidLibrary";   // relativa a la carpeta unity/

    [MenuItem("Exam Rush/Exportar para la app de Android")]
    public static void Exportar()
    {
        if (!BuildPipeline.IsBuildTargetSupported(BuildTargetGroup.Android, BuildTarget.Android))
        {
            EditorUtility.DisplayDialog("Exam Rush",
                "Falta el módulo \"Android Build Support\" de Unity.\n\n" +
                "Unity Hub > Instalaciones > ⚙ de esta versión > Añadir módulos > Android Build Support " +
                "(con OpenJDK y Android SDK & NDK). Después vuelve a exportar.", "Vale");
            return;
        }

        // Escena del juego (si alguien aún no la ha montado en su ordenador, se monta ahora)
        const string escena = "Assets/Scenes/Juego.unity";
        if (!File.Exists(escena)) MontarEscena.Montar();
        EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(escena, true) };

        Configurar();

        string destino = Path.GetFullPath(CarpetaExport);
        if (Directory.Exists(destino)) Directory.Delete(destino, true);

        EditorUserBuildSettings.SwitchActiveBuildTarget(BuildTargetGroup.Android, BuildTarget.Android);
        EditorUserBuildSettings.exportAsGoogleAndroidProject = true;   // proyecto de Gradle, no un .apk

        var opciones = new BuildPlayerOptions
        {
            scenes = new[] { escena },
            locationPathName = destino,
            target = BuildTarget.Android,
            targetGroup = BuildTargetGroup.Android,
            options = BuildOptions.None
        };
        var informe = BuildPipeline.BuildPlayer(opciones);
        if (informe.summary.result != UnityEditor.Build.Reporting.BuildResult.Succeeded)
        {
            Debug.LogError("La exportación para Android ha fallado: " + informe.summary.result + ". Mira los errores de la consola.");
            return;
        }

        PrepararModulo(destino);
        Debug.Log("Juego exportado en " + destino + "/unityLibrary. Abre la carpeta android/ en Android Studio y dale a ▶: " +
                  "el botón Jugar de la app abrirá este juego.");
        EditorUtility.RevealInFinder(destino);
    }

    /// Ajustes para que el módulo funcione dentro de la app de Android
    static void Configurar()
    {
        MontarEscena.PrepararAndroid();   // horizontal, HTTP permitido, nombre del paquete
        PlayerSettings.SetScriptingBackend(NamedBuildTarget.Android, ScriptingImplementation.IL2CPP);
        // ARM64 para los móviles y x86_64 para el emulador de Android Studio
        PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64 | AndroidArchitecture.X86_64;
        // Misma versión mínima que la app (android/app/build.gradle: minSdk 24)
        PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel24;
        // Pantalla de Unity con la Activity clásica (UnityPlayerActivity): es la que abre la app
        PlayerSettings.Android.applicationEntry = AndroidApplicationEntry.Activity;
    }

    /// Lo que la app necesita del proyecto exportado:
    ///  - las propiedades unity.* del gradle.properties de la exportación, en el propio módulo
    ///    (Gradle lee el gradle.properties de la carpeta de cada módulo);
    ///  - quitar el icono de lanzador de Unity: el juego se abre desde la app, no como otra app aparte.
    static void PrepararModulo(string destino)
    {
        string modulo = Path.Combine(destino, "unityLibrary");

        string propiedades = Path.Combine(destino, "gradle.properties");
        if (File.Exists(propiedades))
        {
            var lineas = File.ReadAllLines(propiedades).Where(l => !l.StartsWith("org.gradle."));
            File.WriteAllLines(Path.Combine(modulo, "gradle.properties"), lineas);
        }

        string manifest = Path.Combine(modulo, "src/main/AndroidManifest.xml");
        if (File.Exists(manifest))
        {
            string xml = File.ReadAllText(manifest);
            xml = Regex.Replace(xml, @"<intent-filter>(?:(?!</intent-filter>).)*android\.intent\.category\.LAUNCHER(?:(?!</intent-filter>).)*</intent-filter>",
                "", RegexOptions.Singleline);
            File.WriteAllText(manifest, xml);
        }
    }
}
#endif
