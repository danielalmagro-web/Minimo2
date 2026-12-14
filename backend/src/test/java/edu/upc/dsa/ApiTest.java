package edu.upc.dsa;

import edu.upc.dsa.db.DBUtils;
import edu.upc.dsa.domain.repository.ExamRushManagerImpl;
import org.glassfish.grizzly.http.server.HttpServer;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Arranca el servidor de verdad y prueba la API por HTTP,
 * para comprobar que el JSON que reciben la web y Android es el correcto.
 * Usa MariaDB (base de datos examrush_test); sin MariaDB sale como "skipped".
 */
public class ApiTest {
    static {
        ConfigBDPruebas.usarBaseDeDatosDeTests();
    }

    private static HttpServer server;

    @BeforeClass
    public static void arrancar() throws Exception {
        Assume.assumeTrue("MariaDB no disponible: se salta el test", DBUtils.isAvailable());
        ExamRushManagerImpl.getInstance().clear();
        server = Main.startServer();
    }

    @AfterClass
    public static void parar() {
        if (server == null) return;
        server.shutdownNow();
        ExamRushManagerImpl.getInstance().clear();
    }

    private static String[] llamar(String metodo, String ruta, String json) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(Main.BASE_URI + ruta).openConnection();
        c.setRequestMethod(metodo);
        c.setRequestProperty("Accept", "application/json");
        if (json != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            OutputStream out = c.getOutputStream();
            out.write(json.getBytes(StandardCharsets.UTF_8));
            out.close();
        }
        int status = c.getResponseCode();
        InputStream in = status < 400 ? c.getInputStream() : c.getErrorStream();
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        if (in != null) {
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) buf.write(b, 0, n);
            in.close();
        }
        return new String[]{String.valueOf(status), buf.toString("UTF-8")};
    }

    private static void contiene(String cuerpo, String texto) {
        Assert.assertTrue("Se esperaba '" + texto + "' en: " + cuerpo, cuerpo.replace(" ", "").contains(texto));
    }

    @Test
    public void flujoCompleto() throws Exception {
        // Contraseñas distintas -> 400
        String[] r = llamar("POST", "usuarios/registro",
                "{\"nombre\":\"Alex\",\"email\":\"alex@example.com\",\"password\":\"exam1234\",\"password2\":\"otra1234\"}");
        Assert.assertEquals("400", r[0]);
        contiene(r[1], "\"mensaje\":");

        // Registro correcto -> 201 y sin contraseña en la respuesta
        r = llamar("POST", "usuarios/registro",
                "{\"nombre\":\"Alex\",\"email\":\"alex@example.com\",\"password\":\"exam1234\",\"password2\":\"exam1234\"}");
        Assert.assertEquals("201", r[0]);
        contiene(r[1], "\"id\":1");
        contiene(r[1], "\"nombre\":\"Alex\"");
        Assert.assertFalse(r[1].contains("password"));

        // Email repetido -> 409
        r = llamar("POST", "usuarios/registro",
                "{\"nombre\":\"Alex\",\"email\":\"alex@example.com\",\"password\":\"exam1234\",\"password2\":\"exam1234\"}");
        Assert.assertEquals("409", r[0]);

        // Login
        r = llamar("POST", "usuarios/login", "{\"email\":\"alex@example.com\",\"password\":\"exam1234\"}");
        Assert.assertEquals("200", r[0]);
        r = llamar("POST", "usuarios/login", "{\"email\":\"alex@example.com\",\"password\":\"mala\"}");
        Assert.assertEquals("401", r[0]);

        // Tienda (los objetos de ejemplo se crean al usar el servicio)
        r = llamar("GET", "tienda/objetos", null);
        Assert.assertEquals("200", r[0]);
        Assert.assertTrue(r[1].trim().startsWith("["));
        contiene(r[1], "\"nombre\":\"ApuntesdeJava\"");
        contiene(r[1], "\"ventaja\":");

        r = llamar("POST", "tienda/compras", "{\"jugadorId\":1,\"objetoId\":1,\"cantidad\":1}");
        Assert.assertEquals("200", r[0]);
        contiene(r[1], "\"mensaje\":\"Comprarealizada.\"");
        contiene(r[1], "\"saldo\":80.0");
        contiene(r[1], "\"cantidad\":1");

        // Una lista con un solo elemento tiene que seguir siendo un array JSON
        r = llamar("GET", "jugadores/1/inventario", null);
        Assert.assertEquals("200", r[0]);
        Assert.assertTrue(r[1], r[1].trim().startsWith("["));

        r = llamar("POST", "tienda/devoluciones", "{\"jugadorId\":1,\"objetoId\":1,\"cantidad\":1}");
        Assert.assertEquals("200", r[0]);
        contiene(r[1], "\"saldo\":100.0");

        r = llamar("POST", "tienda/devoluciones", "{\"jugadorId\":1,\"objetoId\":1,\"cantidad\":1}");
        Assert.assertEquals("409", r[0]);

        // Partida (nivel 1: 300 puntos = 10) y ranking
        r = llamar("POST", "partidas", "{\"jugadorId\":1,\"nivel\":1,\"puntuacion\":270,\"duracionSegundos\":45}");
        Assert.assertEquals("201", r[0]);
        contiene(r[1], "\"notaExamen\":9.0");
        contiene(r[1], "\"estrellas\":3");
        contiene(r[1], "\"monedas\":27");          // 9 x (nivel 1 + 2)

        // Sin "nivel" (versiones anteriores del juego) cuenta como nivel 1
        r = llamar("POST", "partidas", "{\"jugadorId\":1,\"puntuacion\":150,\"duracionSegundos\":45}");
        Assert.assertEquals("201", r[0]);
        contiene(r[1], "\"nivel\":1");
        contiene(r[1], "\"notaExamen\":5.0");

        // Nivel 3 bloqueado (todavía no ha aprobado PP) -> 409
        r = llamar("POST", "partidas", "{\"jugadorId\":1,\"nivel\":3,\"puntuacion\":100,\"duracionSegundos\":40}");
        Assert.assertEquals("409", r[0]);

        r = llamar("GET", "jugadores/1/progreso", null);
        Assert.assertEquals("200", r[0]);
        contiene(r[1], "\"nivelMaximo\":2");
        contiene(r[1], "\"niveles\":[");

        r = llamar("GET", "ranking?limite=10", null);
        Assert.assertEquals("200", r[0]);
        Assert.assertTrue(r[1], r[1].trim().startsWith("["));
        contiene(r[1], "\"puesto\":1");
        Assert.assertEquals("200", llamar("GET", "ranking?limite=10&nivel=1", null)[0]);
        Assert.assertEquals("404", llamar("GET", "ranking?nivel=9", null)[0]);

        r = llamar("GET", "jugadores/1", null);
        Assert.assertEquals("200", r[0]);
        contiene(r[1], "\"email\":\"alex@example.com\"");
        contiene(r[1], "\"saldo\":142.0");         // 100 + 27 + 15 monedas de las dos partidas

        r = llamar("GET", "jugadores/1/partidas", null);
        Assert.assertEquals("200", r[0]);
        Assert.assertTrue(r[1], r[1].trim().startsWith("["));

        // Validaciones de servidor: aunque alguien se salte la web, la API no acepta datos incorrectos
        r = llamar("POST", "usuarios/registro",
                "{\"nombre\":\"Sam\",\"email\":\"no-es-un-email\",\"password\":\"exam1234\",\"password2\":\"exam1234\"}");
        Assert.assertEquals("400", r[0]);
        r = llamar("POST", "usuarios/registro",
                "{\"nombre\":\"Sam\",\"email\":\"sam@example.com\",\"password\":\"abcdefgh\",\"password2\":\"abcdefgh\"}");
        Assert.assertEquals("400", r[0]);
        r = llamar("POST", "tienda/compras", "{\"jugadorId\":1,\"objetoId\":1,\"cantidad\":-3}");
        Assert.assertEquals("400", r[0]);
        r = llamar("POST", "tienda/compras", "{\"jugadorId\":1,\"objetoId\":1,\"cantidad\":\"muchos\"}");
        Assert.assertEquals("400", r[0]);
        r = llamar("POST", "tienda/compras", "esto no es JSON");
        Assert.assertEquals("400", r[0]);

        // Errores 404
        r = llamar("GET", "jugadores/999", null);
        Assert.assertEquals("404", r[0]);
        contiene(r[1], "\"status\":404");
    }

    @Test
    public void niveles() throws Exception {
        String[] r = llamar("GET", "niveles", null);
        Assert.assertEquals("200", r[0]);
        Assert.assertTrue(r[1], r[1].trim().startsWith("["));
        contiene(r[1], "\"codigo\":\"IO\"");
        contiene(r[1], "\"puntosParaDiez\":800");

        r = llamar("GET", "niveles/3", null);
        Assert.assertEquals("200", r[0]);
        contiene(r[1], "\"escenario\":\"Biblioteca\"");
        Assert.assertEquals("404", llamar("GET", "niveles/9", null)[0]);
    }

    @Test
    public void swaggerPublicado() throws Exception {
        String[] r = llamar("GET", "swagger.json", null);
        Assert.assertEquals("200", r[0]);
        contiene(r[1], "ExamRushAPI");
    }
}
