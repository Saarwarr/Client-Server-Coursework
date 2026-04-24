/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.dao;

import com.example.model.Room;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomDAO {

    private static final Map<String, Room> ROOMS = new ConcurrentHashMap<>();

    static {
        Room lib301 = new Room("LIB-301", "Library Quiet Study", 40);
        lib301.getSensorIds().add("TEMP-001");
        lib301.getSensorIds().add("CO2-001");
        ROOMS.put("LIB-301", lib301);

        Room eng110 = new Room("ENG-110", "Engineering Lab", 25);
        eng110.getSensorIds().add("OCC-001");
        ROOMS.put("ENG-110", eng110);
    }

    public List<Room> getAll() {
        return new ArrayList<>(ROOMS.values());
    }

    public Room getById(String id) {
        return ROOMS.get(id);
    }

    public boolean existsById(String id) {
        return ROOMS.containsKey(id);
    }

    public void add(Room room) {
        ROOMS.put(room.getId(), room);
    }

    public void update(Room room) {
        ROOMS.put(room.getId(), room);
    }

    public void delete(String id) {
        ROOMS.remove(id);
    }

    public Collection<Room> all() {
        return ROOMS.values();
    }
}
