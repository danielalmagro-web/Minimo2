package edu.upc.dsa;

import edu.upc.dsa.db.DBUtils;
import edu.upc.dsa.services.CorsFilter;
import io.swagger.jaxrs.config.BeanConfig;
import org.apache.log4j.Logger;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.http.server.StaticHttpHandler;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.File;
import java.io.IOException;
import java.net.BindException;
import java.net.URI;

/**
 * Punto de entrada del servidor.
 *  - API REST:  http://localhost:8080/dsaApp/
 *  - Web:       http://localhost:8080/            (carpeta webapp/ del repositorio)
 *  - Swagger:   http://localhost:8080/swagger/
 *
 * Producción (ver docs/DESPLIEGUE.md): se escucha en 0.0.0.0
 * para que se pueda entrar desde otros ordenadores, y el puerto y el nombre público se
 * configuran con SERVER_PORT y SERVER_PUBLIC_HOST (o -Dserver.port=..., -Dserver.publicHost=...).
 */
public class Main {
    final static Logger logger = Logger.getLogger(Main.class);

    private static final String BIND_HOST = config("server.bindHost", "SERVER_BIND_HOST", "0.0.0.0");
    public static final String PORT = config("server.port", "SERVER_PORT", "8080");
    /** Nombre con el que se entra desde fuera (por ejemplo dsa3.upc.edu:8080). Lo usa Swagger. */
    public static final String PUBLIC_HOST = config("server.publicHost", "SERVER_PUBLIC_HOST", "localhost:" + PORT);
    /** Dirección donde escucha el servidor (0.0.0.0 = todas las interfaces de red). */
    public static final String BIND_URI = "http://" + BIND_HOST + ":" + PORT + "/dsaApp/";
    /** Dirección para conectarse desde el mismo ordenador (la usan los tests). */
    public static final String BASE_URI = "http://localhost:" + PORT + "/dsaApp/";

    private static String config(String systemProperty, String envVar, String defaultValue) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isEmpty()) value = System.getenv(envVar);
        if (value == null || value.isEmpty()) return defaultValue;
        return value;
    }

    /** Crea el servidor sin arrancarlo (así en main se puede controlar el error de puerto ocupado). */
    public static HttpServer createServer() {
        // Busca los servicios REST en el paquete edu.upc.dsa.services
        final ResourceConfig rc = new ResourceConfig().packages("edu.upc.dsa.services");
        rc.register(MyExceptionMapper.class);
        rc.register(CorsFilter.class);

        rc.register(io.swagger.jaxrs.listing.ApiListingResource.class);
        rc.register(io.swagger.jaxrs.listing.SwaggerSerializers.class);

        BeanConfig beanConfig = new BeanConfig();
        beanConfig.setHost(PUBLIC_HOST);
        beanConfig.setBasePath("/dsaApp");
        beanConfig.setContact("Grupo Exam Rush - EETAC");
        beanConfig.setDescription("API REST de Exam Rush: usuarios, tienda, inventario, partidas y ranking");
        beanConfig.setResourcePackage("edu.upc.dsa.services");
        beanConfig.setTitle("Exam Rush API");
        beanConfig.setVersion("1.0.0");
        beanConfig.setScan(true);

        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BIND_URI), rc, false);
    }

    /** Crea y arranca el servidor (lo usan los tests). */
    public static HttpServer startServer() throws IOException {
        HttpServer server = createServer();
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        logger.info("Binding REST API to " + BIND_URI);
        // Los datos se guardan en MariaDB: si no está arrancada se avisa ya al empezar
        if (DBUtils.isAvailable()) logger.info("Conectado a MariaDB: " + DBUtils.getUrl());
        else logger.error("No se puede conectar con MariaDB (" + DBUtils.getUrl() + "). Arráncala y ejecuta backend/db/schema.sql");
        final HttpServer server = createServer();

        // La web está en la carpeta webapp/ del repositorio (al lado de backend/).
        // Se prueban las dos rutas para que funcione tanto arrancando desde backend/ como desde la raíz.
        File webapp = new File("../webapp").exists() ? new File("../webapp") : new File("webapp");
        logger.info("Configuring static handler for: " + webapp.getAbsolutePath());
        if (!webapp.exists()) logger.error("WARNING: carpeta webapp NO encontrada en " + webapp.getAbsolutePath());
        server.getServerConfiguration().addHttpHandler(new StaticHttpHandler(webapp.getPath()), "/");

        try {
            server.start();
        } catch (IOException e) {
            if (findBindException(e) != null) {
                logger.error("No se pudo usar " + BIND_HOST + ":" + PORT + " (puerto ocupado).");
                logger.error("Mira quién lo usa: ss -tlnp | grep " + PORT + "   o arranca en otro: SERVER_PORT=8081 ./start_server.sh");
            }
            throw e;
        }

        System.out.println("Exam Rush en marcha:");
        System.out.println("  Web:     http://" + PUBLIC_HOST + "/");
        System.out.println("  API:     http://" + PUBLIC_HOST + "/dsaApp/");
        System.out.println("  Swagger: http://" + PUBLIC_HOST + "/swagger/");
        System.out.println("Para parar: ENTER en esta terminal, o Ctrl+C");

        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        if (System.in.read() == -1) {
            // Sin terminal (por ejemplo con nohup en el servidor): se queda en marcha hasta Ctrl+C / kill
            try {
                Thread.currentThread().join();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        server.shutdownNow();
    }

    private static BindException findBindException(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause())
            if (t instanceof BindException) return (BindException) t;
        return null;
    }
}
