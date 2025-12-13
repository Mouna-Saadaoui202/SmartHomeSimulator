package com.smarthome;

import java.util.*;

public class Home {
    private final List<Room> rooms = new ArrayList<>();

    public void addRoom(Room r) { rooms.add(r); }
    public boolean removeRoom(String roomId) { return rooms.removeIf(r -> r.getId().equals(roomId)); }
    public List<Room> getRooms() { return Collections.unmodifiableList(rooms); }
}
 
