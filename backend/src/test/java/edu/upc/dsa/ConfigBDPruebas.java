package edu.upc.dsa;

/**
 * Los tests con base de datos trabajan siempre con examrush_test, nunca con examrush.
 * mvn test ya lo indica en el pom.xml; esto lo asegura también al lanzar un test desde IntelliJ (▶).
 */
public final class ConfigBDPruebas {
    private ConfigBDPruebas() {
    }

    public static void usarBaseDeDatosDeTests() {
        if (System.getProperty("db.name") == null) System.setProperty("db.name", "examrush_test");
    }
}
