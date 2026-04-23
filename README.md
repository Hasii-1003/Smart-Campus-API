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
### Steps
- Open NetBeans
- Click File → Open Project
- Select the Smart_Campus_API (Maven project)
- Ensure Tomcat Server is configured under Services
- Right-click the project → Run

NetBeans will build and deploy the project automatically.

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

## Sample CURL Commands

1. Discovery

## Base URL
```bash
BASE="http://localhost:8080/Smart_Campus_API/api/v1" 

2. Create a room

curl -i -X POST "$BASE/rooms" \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 40,
    "sensorIds": []
  }'
