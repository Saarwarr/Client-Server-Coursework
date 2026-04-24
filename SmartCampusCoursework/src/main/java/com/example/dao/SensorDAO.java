package com.example.dao;

import com.example.model.Sensor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SensorDAO {

    private static final Map<String, Sensor> SENSORS = new ConcurrentHashMap<>();

    static {
        SENSORS.put("TEMP-001", new Sensor("TEMP-001", "Temperature", "ACTIVE", 21.5, "LIB-301"));
        SENSORS.put("CO2-001", new Sensor("CO2-001", "CO2", "ACTIVE", 420.0, "LIB-301"));
        SENSORS.put("OCC-001", new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "ENG-110"));
    }

    public List<Sensor> getAll() {
        return new ArrayList<>(SENSORS.values());
    }

    public Sensor getById(String id) {
        return SENSORS.get(id);
    }

    public boolean existsById(String id) {
        return SENSORS.containsKey(id);
    }

    public void add(Sensor sensor) {
        SENSORS.put(sensor.getId(), sensor);
    }

    public void update(Sensor sensor) {
        SENSORS.put(sensor.getId(), sensor);
    }

    public void delete(String id) {
        SENSORS.remove(id);
    }

    public List<Sensor> findByType(String type) {
        List<Sensor> matches = new ArrayList<>();
        for (Sensor s : SENSORS.values()) {
            if (s.getType() != null && s.getType().equalsIgnoreCase(type)) {
                matches.add(s);
            }
        }
        return matches;
    }
}
