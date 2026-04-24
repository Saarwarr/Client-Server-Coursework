/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.exception;


import com.example.model.ErrorMessage;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
/**
 *
 * @author sarwa
 */

@Provider
public class CatchAllExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(CatchAllExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {

        
        LOGGER.log(Level.SEVERE, "Unhandled exception intercepted by global mapper", exception);

        
        ErrorMessage error = new ErrorMessage(
            "An unexpected internal error occurred. Please contact support "
            + "if the problem persists.",
            500,
            "https://myuniversity.edu/api/docs/errors#internal-server-error"
        );

        return Response.status(Status.INTERNAL_SERVER_ERROR)
                       .entity(error)
                       .build();
    }
}
