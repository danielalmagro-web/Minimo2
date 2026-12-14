package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.repository.ExamRushManager;
import edu.upc.dsa.domain.repository.ExamRushManagerImpl;
import edu.upc.dsa.domain.to.ErrorTO;
import edu.upc.dsa.domain.to.JugadorTO;
import edu.upc.dsa.domain.to.ProgresoTO;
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

@Api(value = "/jugadores", description = "Perfil, inventario, historial y progreso de un jugador")
@Path("/jugadores")
public class JugadoresService {

    private final ExamRushManager em;

    public JugadoresService() {
        this.em = ExamRushManagerImpl.getInstance();
    }

    @GET
    @ApiOperation(value = "Consultar el perfil de un jugador")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Jugador", response = JugadorTO.class),
            @ApiResponse(code = 404, message = "Jugador inexistente", response = ErrorTO.class)
    })
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getJugador(@PathParam("id") int id) {
        try {
            return Response.status(200).entity(new JugadorTO(this.em.getJugador(id))).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }

    @GET
    @ApiOperation(value = "Consultar el inventario de un jugador")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Inventario", response = Inventario.class, responseContainer = "List"),
            @ApiResponse(code = 404, message = "Jugador inexistente", response = ErrorTO.class)
    })
    @Path("/{id}/inventario")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getInventario(@PathParam("id") int id) {
        try {
            List<Inventario> inventario = this.em.getInventario(id);
            GenericEntity<List<Inventario>> entity = new GenericEntity<List<Inventario>>(inventario) {};
            return Response.status(200).entity(entity).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }

    @GET
    @ApiOperation(value = "Consultar las 10 partidas más recientes de un jugador")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Historial", response = Partida.class, responseContainer = "List"),
            @ApiResponse(code = 404, message = "Jugador inexistente", response = ErrorTO.class)
    })
    @Path("/{id}/partidas")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPartidas(@PathParam("id") int id) {
        try {
            List<Partida> partidas = this.em.getPartidas(id);
            GenericEntity<List<Partida>> entity = new GenericEntity<List<Partida>>(partidas) {};
            return Response.status(200).entity(entity).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }

    @GET
    @ApiOperation(value = "Consultar el progreso por niveles",
            notes = "Para el mapa de niveles: mejor nota, estrellas y si cada nivel está desbloqueado")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Progreso", response = ProgresoTO.class),
            @ApiResponse(code = 404, message = "Jugador inexistente", response = ErrorTO.class)
    })
    @Path("/{id}/progreso")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getProgreso(@PathParam("id") int id) {
        try {
            return Response.status(200).entity(this.em.getProgreso(id)).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }
}
