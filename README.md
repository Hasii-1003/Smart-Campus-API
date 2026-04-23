# "Smart Campus" Sensor & Room Management API (JAX-RS)

## Client-Server Architectures - Coursework (2025/26)

### Duwalage Hasini Randika Siriwardena | w2121379 | 20241565

---

## Overview
This project is a RESTful API for managing Rooms, Sensors, and Sensor Readings in a Smart Campus environment. It is built using JAX-RS (Jersey) and deployed on Apache Tomcat. All data is stored in-memory using thread-safe Java collections (no database required).

---

## Tech Stack
- Java 11+
- JAX-RS (Jersey)
- Apache Tomcat 9
- Maven (WAR packaging)

---

## Running the Project (NetBeans + Tomcat)

### Prerequisites
- NetBeans IDE
- Apache Tomcat 9 configured in NetBeans
- JDK 11 or higher

---

## Base URL
http://localhost:8080/smart-campus-api/api/v1

---

## API Endpoints

### Discovery
- GET /api/v1

### Rooms
- Create a room - POST /api/v1/rooms
- Get a specific room - GET /api/v1/rooms/{roomId}
- Delete a room - DELETE /api/v1/rooms/{roomId}
- Get all rooms - GET /api/v1/rooms

---
### Sensors
- Create a sensor - POST /api/v1/sensors
- Get all sensors - GET /api/v1/sensors
- Filter sensors by type - GET /api/v1/sensors?type=CO2

---
### Sensor Readings
- Add reading - POST /api/v1/sensors/{sensorId}/readings
- Get readings - GET /api/v1/sensors/{sensorId}/readings

---
