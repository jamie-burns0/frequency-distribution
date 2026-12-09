package me.jamieburns;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidFormatExceptionMapper implements ExceptionMapper<InvalidFormatException> {

    private ApiResponseHelper helper;

    public InvalidFormatExceptionMapper(ApiResponseHelper helper) {
        this.helper = helper;
    }

    @Override
    public Response toResponse(InvalidFormatException exception) {
        return helper.newErrorResponse(exception.getOriginalMessage());
    }
}
