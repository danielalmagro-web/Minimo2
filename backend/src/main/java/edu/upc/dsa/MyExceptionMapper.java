package edu.upc.dsa;

import edu.upc.dsa.domain.to.ErrorTO;
import edu.upc.dsa.orm.OrmException;
import org.apache.log4j.Logger;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Convierte cualquier excepción no controlada en una respuesta JSON {status, mensaje}.
 */
@Provider
public class MyExceptionMapper implements ExceptionMapper<Exception> {
    final static Logger logger = Logger.getLogger(MyExceptionMapper.class);

    @Override
    public Response toResponse(Exception ex) {
        if (ex instanceof WebApplicationException) {
            // Errores de Jersey (404 de ruta, JSON mal formado, etc.)
            int status = ((WebApplicationException) ex).getResponse().getStatus();
            String mensaje = status == 400
                    ? "Los datos enviados no tienen el formato correcto (revisa los tipos de cada campo)."
                    : "Petición no válida.";
            return Response.status(status).entity(new ErrorTO(status, mensaje))
                    .type(MediaType.APPLICATION_JSON).build();
        }
        if (ex instanceof OrmException) {
            logger.error("Error de base de datos", ex);
            return Response.status(500).entity(new ErrorTO(500, "Error de la base de datos. ¿Está arrancada MariaDB?"))
                    .type(MediaType.APPLICATION_JSON).build();
        }
        logger.error("Error no controlado", ex);
        return Response.status(500).entity(new ErrorTO(500, "Error interno del servidor."))
                .type(MediaType.APPLICATION_JSON).build();
    }
}
