package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.repository.ExamRushManager;
import edu.upc.dsa.domain.repository.ExamRushManagerImpl;
import edu.upc.dsa.domain.requests.PartidaRequest;
import edu.upc.dsa.domain.to.ErrorTO;
import edu.upc.dsa.exceptions.ExamRushException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Api(value = "/partidas", description = "Guardar el resultado de una partida")
@Path("/partidas")
public class PartidasService {

    private final ExamRushManager em;

    public PartidasService() {
        this.em = ExamRushManagerImpl.getInstance();
    }

    @POST
    @ApiOperation(value = "Registrar una partida",
            notes = "Calcula la nota según los puntos que pide el nivel, las estrellas y las monedas (se suman al saldo), "
                    + "gasta el objeto elegido (objetoId) y guarda el progreso del jugador")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Partida guardada", response = Partida.class),
            @ApiResponse(code = 400, message = "Datos incorrectos", response = ErrorTO.class),
            @ApiResponse(code = 404, message = "Jugador, nivel u objeto inexistente", response = ErrorTO.class),
            @ApiResponse(code = 409, message = "Nivel bloqueado o no tiene el objeto", response = ErrorTO.class)
    })
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registrarPartida(PartidaRequest r) {
        if (r == null) return Respuestas.error(400, "Faltan los datos de la partida.");
        try {
            Partida p = this.em.registrarPartida(r.getJugadorId(), r.getNivel(), r.getPuntuacion(),
                    r.getDuracionSegundos(), r.getObjetoId());
            return Response.status(201).entity(p).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }
}
