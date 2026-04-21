package com.smartcampus.store;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.ws.rs.NotFoundException;

@Singleton
public class CampusDataStore {

    private static final Logger LOG = Logger.getLogger(CampusDataStore.class.getName());

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> readingsBySensor = new ConcurrentHashMap<>();

    public List<Room> listRooms() {
        LOG.fine("Listing all rooms");
        return new ArrayList<>(rooms.values());
    }

    public Room getRoom(String id) {
        Room room = rooms.get(id);
        if (room == null) {
            LOG.info("Room not found: " + id);
            throw new NotFoundException("Room not found: " + id);
        }
        return room;
    }

    public Room createRoom(Room input) {
        Objects.requireNonNull(input, "room");
        String id = input.getId();
        if (id == null || id.isBlank()) {
            LOG.warning("Rejecting room create: missing id");
            throw new IllegalArgumentException("Room id is required");
        }
        if (rooms.putIfAbsent(id, copyRoom(input)) != null) {
            LOG.info("Rejecting room create: duplicate id " + id);
            throw new IllegalStateException("Room already exists: " + id);
        }
        LOG.info("Room created: " + id);
        return getRoom(id);
    }

    public void deleteRoom(String id) {
        Room room = getRoom(id);
        boolean hasActive = sensors.values().stream()
                .anyMatch(s -> id.equals(s.getRoomId()) && "ACTIVE".equalsIgnoreCase(s.getStatus()));
        if (hasActive) {
            LOG.info("Rejecting room delete: active sensors remain in " + id);
            throw new RoomNotEmptyException("Room still has active sensors: " + id);
        }
        List<String> sensorIdsInRoom = sensors.values().stream()
                .filter(s -> id.equals(s.getRoomId()))
                .map(Sensor::getId)
                .collect(Collectors.toList());
        for (String sensorId : sensorIdsInRoom) {
            sensors.remove(sensorId);
            readingsBySensor.remove(sensorId);
        }
        room.getSensorIds().clear();
        rooms.remove(id);
        LOG.info("Room deleted: " + id);
    }

    public Sensor createSensor(Sensor input) {
        Objects.requireNonNull(input, "sensor");
        String id = input.getId();
        if (id == null || id.isBlank()) {
            LOG.warning("Rejecting sensor create: missing id");
            throw new IllegalArgumentException("Sensor id is required");
        }
        String roomId = input.getRoomId();
        if (roomId == null || roomId.isBlank() || !rooms.containsKey(roomId)) {
            LOG.info("Rejecting sensor create: room not found for roomId=" + roomId);
            throw new LinkedResourceNotFoundException("roomId does not reference an existing room: " + roomId);
        }
        if (sensors.putIfAbsent(id, copySensor(input)) != null) {
            LOG.info("Rejecting sensor create: duplicate id " + id);
            throw new IllegalStateException("Sensor already exists: " + id);
        }
        Room room = rooms.get(roomId);
        if (!room.getSensorIds().contains(id)) {
            room.getSensorIds().add(id);
        }
        LOG.info("Sensor created: " + id + " in room " + roomId);
        return getSensor(id);
    }

    public Sensor getSensor(String id) {
        Sensor sensor = sensors.get(id);
        if (sensor == null) {
            LOG.info("Sensor not found: " + id);
            throw new NotFoundException("Sensor not found: " + id);
        }
        return sensor;
    }

    public List<Sensor> listSensors(String typeFilter) {
        LOG.fine("Listing sensors; typeFilter=" + typeFilter);
        if (typeFilter == null || typeFilter.isBlank()) {
            return new ArrayList<>(sensors.values());
        }
        return sensors.values().stream()
                .filter(s -> s.getType() != null && s.getType().equalsIgnoreCase(typeFilter.trim()))
                .collect(Collectors.toList());
    }

    public List<SensorReading> listReadings(String sensorId) {
        getSensor(sensorId);
        return Collections.unmodifiableList(
                readingsBySensor.getOrDefault(sensorId, Collections.emptyList()));
    }

    public SensorReading appendReading(String sensorId, SensorReading reading) {
        Sensor sensor = getSensor(sensorId);
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            LOG.info("Rejecting reading POST: sensor in MAINTENANCE: " + sensorId);
            throw new SensorUnavailableException("Sensor is in MAINTENANCE and cannot accept readings: " + sensorId);
        }
        Objects.requireNonNull(reading, "reading");
        String rid = reading.getId();
        if (rid == null || rid.isBlank()) {
            rid = UUID.randomUUID().toString();
        }
        long ts = reading.getTimestamp() > 0 ? reading.getTimestamp() : System.currentTimeMillis();
        SensorReading stored = new SensorReading(rid, ts, reading.getValue());
        readingsBySensor.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>()).add(stored);
        sensor.setCurrentValue(stored.getValue());
        LOG.info("Reading appended for sensor " + sensorId + " value=" + stored.getValue());
        return stored;
    }

    private static Room copyRoom(Room r) {
        Room copy = new Room(r.getId(), r.getName(), r.getCapacity());
        copy.setSensorIds(r.getSensorIds() == null ? new ArrayList<>() : new ArrayList<>(r.getSensorIds()));
        return copy;
    }

    private static Sensor copySensor(Sensor s) {
        return new Sensor(s.getId(), s.getType(), s.getStatus(), s.getCurrentValue(), s.getRoomId());
    }
}
