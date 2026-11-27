package ru.mealcard.controller;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ru.mealcard.dto.request.DispatcherRequestDTO;
import ru.mealcard.dto.response.DispatcherResponseDTO;
import ru.mealcard.service.DispatcherService;

@Path("/api/dispatcher")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DispatcherResource {

    @Inject
    DispatcherService dispatcherService;

    @POST
    @Path("/get-datasource-by-account")
    public Response getDatasource(@Valid DispatcherRequestDTO requestDTO, @Context HttpHeaders headers) {
        String authHeader = headers.getHeaderString(HttpHeaders.AUTHORIZATION);

        try {
            DispatcherResponseDTO response = dispatcherService.process(requestDTO, authHeader);
            return Response.ok(response).build();

        } catch (WebApplicationException e) {
            return Response.status(e.getResponse().getStatus())
                    .entity(e.getMessage())
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }

    }

}
