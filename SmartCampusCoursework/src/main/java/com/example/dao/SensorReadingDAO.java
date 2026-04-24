package com.example.dao;

import com.example.model.SensorReading;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SensorReadingDAO {

    private static final Map<String, List<SensorReading>> READINGS = new ConcurrentHashMap<>();

    public List<SensorReading> getAllForSensor(String sensorId) {
        List<SensorReading> list = READINGS.get(sensorId);
        if (list == null) {
            return new ArrayList<>();
        }
        synchronized (list) {
            return new ArrayList<>(list);
        }
    }

    public void add(String sensorId, SensorReading reading) {
        List<SensorReading> list = READINGS.computeIfAbsent(
                sensorId,
                k -> Collections.synchronizedList(new ArrayList<>())
        );
        list.add(reading);
    }
}
