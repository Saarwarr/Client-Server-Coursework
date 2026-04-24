package com.example.resource;

import com.example.dao.SensorDAO;
import com.example.dao.SensorReadingDAO;
import com.example.exception.SensorUnavailableException;
import com.example.model.Sensor;
import com.example.model.SensorReading;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

public class SensorReadingResource {

    private final Sensor parentSensor;
    private final SensorDAO sensorDAO;
    private final SensorReadingDAO readingDAO = new SensorReadingDAO();

    public SensorReadingResource(Sensor parentSensor, SensorDAO sensorDAO) {
        this.parentSensor = parentSensor;
        this.sensorDAO = sensorDAO;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<SensorReading> getHistory() {
        return readingDAO.getAllForSensor(parentSensor.getId());
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading incoming) {

        if ("MAINTENANCE".equalsIgnoreCase(parentSensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor " + parentSensor.getId() + " is currently in MAINTENANCE "
                    + "and cannot accept new readings. Restore the sensor to ACTIVE "
                    + "status before submitting readings."
            );
        }

        SensorReading reading = new SensorReading(
                UUID.randomUUID().toString(),
                System.currentTimeMillis(),
                incoming.getValue()
        );

        readingDAO.add(parentSensor.getId(), reading);
        parentSensor.setCurrentValue(reading.getValue());
        sensorDAO.update(parentSensor);

        return Response.status(Response.Status.CREATED)
                .entity(reading)
                .build();
    }
}
