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

### 1. Discovery

```bash
curl -i http://localhost:8080/smart-campus-api/api/v1
```

---

### 2. Create a Room

```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 40
  }'
```

---

### 3. Get All Rooms

```bash
curl -i http://localhost:8080/smart-campus-api/api/v1/rooms
```

---

### 4. Get One Room

```bash
curl -i http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301
```

---

### 5. Delete a Room

```bash
curl -i -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301
```

--- 

### 6. Create a sensor

```bash
curl -X POST "$BASE/sensors" \
  -H "Content-Type: application/json" \
  -d '{
        "id": "TEMP-MAINT-01",
        "type": "Temperature",
        "status": "MAINTENANCE",
        "currentValue": 0,
         "roomId": "LIB-301"
      }'
```

--- 

## Error Handling (Expected Status Codes)
- 409 Conflict: deleting a room that still has ACTIVE sensors
JSON body: { "error": "...", "code": "ROOM_NOT_EMPTY" }
- 422 Unprocessable Entity: creating a sensor with a roomId that does not exist
JSON body: { "error": "...", "code": "LINKED_RESOURCE_NOT_FOUND" }
- 500 Internal Server Error: unexpected errors are caught by the global mapper
JSON body: { "error": "INTERNAL_ERROR", "message": "Something went wrong on the server. Please try again later." }

## Design Decisions & Coursework Questions

### Part 1.1: Default lifecycle of a JAX-RS Resource class
In Jersey, resource classes are typically request-scoped by default, meaning a new instance per request.
Because of this, in-memory state should not be stored in per-request resource fields. Shared in-memory data must live in a single shared component (e.g., a singleton store) and must be made thread-safe (e.g., ConcurrentHashMap) because multiple requests can run concurrently.

### Part 1.2: Why Hypermedia (HATEOAS) is valuable
Hypermedia links make the API self-discoverable. Clients can navigate using links provided in responses rather than hard-coding endpoints. This reduces coupling, improves evolvability, and is often more client-friendly than relying only on static documentation.

### Part 2.1: Returning only IDs vs full room objects
- IDs only: smaller responses, but clients often need many follow-up requests.
- Full objects: fewer round-trips, but larger payloads and more bandwidth. A common balance is returning summaries for collections and full details via GET /rooms/{id}.

### Part 2.2: Is DELETE idempotent?
DELETE is intended to be idempotent: repeating the same DELETE should not keep changing state after the first successful deletion. A second delete may return 404 (already gone) or 204 depending on design, but the server state remains unchanged after the first delete. In this API, deletion is also blocked with 409 when the room still contains active sensors.

### Part 3.1: What happens if client sends wrong Content-Type with @Consumes(JSON)?
If a client sends a body with a media type not matching application/json, JAX-RS typically responds with 415 Unsupported Media Type because the method cannot consume that format.

### Part 3.2: Why query parameter filtering is better than path filtering
Query parameters are the standard REST approach for filtering/searching collections. They are composable (multiple filters), avoid path explosion, and keep clean resource modeling compared to embedding every filter into a path segment.

### Part 4.1: Benefits of Sub-Resource Locator pattern
It improves separation of concerns and maintainability by delegating nested logic into a dedicated class, avoiding a large “god controller” and making the API easier to extend.

### Part 5.2: Why 422 is more accurate than 404 for missing references inside a valid JSON payload
404 indicates the URL resource is missing. Here, the endpoint is valid, but the payload contains an invalid reference (a missing linked room), so 422 Unprocessable Entity better matches “semantic validation failed.”

### Part 5.4: Security risks of exposing stack traces
Stack traces can leak internal class names, file paths, library versions, and logic details that attackers can use for reconnaissance and targeted exploitation. A global mapper prevents this information disclosure while still logging details server-side.

### Part 5.5: Why use JAX-RS filters for logging
Filters implement cross-cutting logging consistently across all endpoints and responses (including errors) without duplicating logging code in every resource method.


