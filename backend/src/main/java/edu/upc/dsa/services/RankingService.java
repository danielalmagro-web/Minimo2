package edu.upc.dsa.services;

import edu.upc.dsa.domain.repository.ExamRushManager;
import edu.upc.dsa.domain.repository.ExamRushManagerImpl;
import edu.upc.dsa.domain.to.ErrorTO;
import edu.upc.dsa.domain.to.RankingTO;
import edu.upc.dsa.exceptions.ExamRushException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Api(value = "/ranking", description = "Mejores puntuaciones")
@Path("/ranking")
public class RankingService {

    private final ExamRushManager em;

    public RankingService() {
        this.em = ExamRushManagerImpl.getInstance();
    }

    @GET
    @ApiOperation(value = "Consultar el ranking",
            notes = "Ordenado por puntuación, de mayor a menor. Con ?nivel=N solo las partidas de ese nivel")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Ranking", response = RankingTO.class, responseContainer = "List"),
            @ApiResponse(code = 400, message = "Límite no válido", response = ErrorTO.class),
            @ApiResponse(code = 404, message = "Nivel inexistente", response = ErrorTO.class)
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRanking(@QueryParam("limite") @DefaultValue("10") int limite,
                               @QueryParam("nivel") @DefaultValue("0") int nivel) {
        try {
            List<RankingTO> ranking = this.em.getRanking(limite, nivel);
            GenericEntity<List<RankingTO>> entity = new GenericEntity<List<RankingTO>>(ranking) {};
            return Response.status(200).entity(entity).build();
        } catch (ExamRushException e) {
            return Respuestas.error(e);
        }
    }
}
