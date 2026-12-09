package me.jamieburns;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ApiResponseHelper {

    private String version;

    public void version(String version) {
        this.version = version;
    }

    Response newEmptyResponse() {
        return newOkResponse(List.of());
    }

    Response newOkResponse(List<Frequency> list) {
        return Response
            .ok()
            .type(MediaType.APPLICATION_JSON)
            .entity(
                ApiResponse.ok(version, list)
            )
            .build();
    }

    Response newErrorResponse(String errorMessage) {
        return Response
            .ok()
            .type(MediaType.APPLICATION_JSON)
            .entity(
                ApiResponse.error(errorMessage)
            )
            .build();
    }
}
