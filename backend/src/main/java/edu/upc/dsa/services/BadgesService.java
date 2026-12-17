package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Badge;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Api(value = "/user", description = "Endpoint de insignias de usuario")
@Path("/user")
public class BadgesService {

    @GET
    @ApiOperation(value = "Obtener insignias de un usuario", notes = "Devuelve una lista dummy de insignias según el id")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Successful", response = Badge.class, responseContainer = "List")
    })
    @Path("/{id}/badges")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBadges(@PathParam("id") String id) {
        System.out.println("Petición GET /user/" + id + "/badges recibida");

        List<Badge> badges = new ArrayList<>();

        if (id.equals("xxxxxx") || id.equals("1")) {
            badges.add(new Badge("master del universo", "https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png"));
            badges.add(new Badge("rey/reina de xxx", "https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png"));
        } else {
            badges.add(new Badge("becario enfurismado", "https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png"));
            badges.add(new Badge("el bachiller", "https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png"));
        }

        GenericEntity<List<Badge>> entity = new GenericEntity<List<Badge>>(badges) {};
        return Response.status(200).entity(entity).build();
    }
}
