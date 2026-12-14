package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Nivel;
import edu.upc.dsa.domain.repository.ExamRushManager;
import edu.upc.dsa.domain.repository.ExamRushManagerImpl;
import edu.upc.dsa.domain.to.ErrorTO;
import edu.upc.dsa.exceptions.ExamRushException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Api(value = "/niveles", description = "Niveles del juego (una asignatura por nivel) y su dificultad")
@Path("/niveles")
public class NivelesService {

    private final ExamRushManager em;

    public NivelesService() {
        this.em = ExamRushManagerImpl.getInstance();
    }

    @GET
    @ApiOperation(value = "Listar los niveles", notes = "IO, PP, SO, DSA y EA, del más fácil al más difícil")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Lista de niveles", response = Nivel.class, responseContainer = "List")
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getNiveles() {
        List<Nivel> niveles = this.em.getNiveles();
        GenericEntity<List<Nivel>> entity = new GenericEntity<List<Nivel>>(niveles) {};
        return Response.status(200).entity(entity).build();
    }

    @GET
    @ApiOperation(value = "Consultar un nivel")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Nivel", response = Nivel.class),
            @ApiResponse(code = 404, message = "Nivel inexistente", response = ErrorTO.class)
    })
    @Path("/{numero}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getNivel(@PathParam("numero") int numero) {
        try {
            return Response.status(200).entity(this.em.getNivel(numero)).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }
}
