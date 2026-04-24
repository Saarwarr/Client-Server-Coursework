package com.example.resource;

import com.example.dao.RoomDAO;
import com.example.dao.SensorDAO;
import com.example.exception.DataNotFoundException;
import com.example.exception.LinkedResourceNotFoundException;
import com.example.model.Room;
import com.example.model.Sensor;
import java.net.URI;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/sensors")
public class SensorResource {

    private final SensorDAO sensorDAO = new SensorDAO();
    private final RoomDAO roomDAO = new RoomDAO();

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Sensor> getAllSensors(@QueryParam("type") String type) {
        if (type == null || type.trim().isEmpty()) {
            return sensorDAO.getAll();
        }
        return sensorDAO.findByType(type);
    }

    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Sensor getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorDAO.getById(sensorId);
        if (sensor == null) {
            throw new DataNotFoundException("Sensor with ID " + sensorId + " not found.");
        }
        return sensor;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor, @Context UriInfo uriInfo) {

        // Integrity check: the referenced room must exist.
        String roomId = sensor.getRoomId();
        if (roomId == null || !roomDAO.existsById(roomId)) {
            throw new LinkedResourceNotFoundException(
                    "Cannot register sensor: Room with ID '" + roomId + "' does not exist."
            );
        }

        // Persist the sensor.
        sensorDAO.add(sensor);

        
        Room parentRoom = roomDAO.getById(roomId);
        if (!parentRoom.getSensorIds().contains(sensor.getId())) {
            parentRoom.getSensorIds().add(sensor.getId());
            roomDAO.update(parentRoom);
        }

        // Build the Location header URI for the new resource.
        URI newSensorUri = uriInfo.getAbsolutePathBuilder()
                .path(sensor.getId())
                .build();

        return Response.created(newSensorUri)
                .entity(sensor)
                .build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsSubResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorDAO.getById(sensorId);
        if (sensor == null) {
            throw new DataNotFoundException("Sensor with ID " + sensorId + " not found.");
        }
        return new SensorReadingResource(sensor, sensorDAO);
    }
}
