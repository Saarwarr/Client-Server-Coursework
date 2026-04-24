# Client-Server Coursework
# Smart Campus Sensor & Room Management API

**Module:** 5COSC022W – Client-Server Architectures

**Student:** `Sarwar Jahedi`
**Student ID:** `w1983943`
**Repository:** `https://github.com/Saarwarr/Client-Server-Coursework.git`

---

## 1. Overview

The Smart Campus API is a RESTful web service, built with **JAX-RS (Jersey)** on a servlet container, that manages rooms and their deployed sensors across a university campus. It is designed for facilities managers and automated building systems to query campus state and submit live sensor readings.

The API is built upon these three core resources:

- **Rooms** — physical spaces with a capacity and a list of sensor IDs deployed inside them.
- **Sensors** — hardware units of various types (Temperature, CO2, Occupancy, etc.) attached to a specific room, each with a current operational status.
- **Sensor Readings** — the historical log of measurements produced by each sensor, exposed as a nested sub-resource under the parent sensor.

Data is held **in-memory** using `ConcurrentHashMap` structures (no database is used as is stated in the coursework brief). All API responses are JSON. The API follows RESTful principles: predictable URL hierarchies, semantically correct HTTP status codes, HATEOAS-style discovery, and a dedicated layer of exception mappers that guarantee no raw stack traces ever reach a client.

### Base URL

```
http://localhost:8080/StudentApiDAO/api/v1
```

### Endpoint Summary

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/` | Discovery metadata and resource links |
| GET | `/rooms` | List all rooms |
| GET | `/rooms/{roomId}` | Fetch a single room |
| POST | `/rooms` | Create a new room |
| DELETE | `/rooms/{roomId}` | Delete a room (blocked if sensors assigned) |
| GET | `/sensors` | List all sensors; optional `?type=X` filter |
| GET | `/sensors/{sensorId}` | Fetch a single sensor |
| POST | `/sensors` | Register a new sensor (validates `roomId`) |
| GET | `/sensors/{sensorId}/readings` | Fetch the sensor's reading history |
| POST | `/sensors/{sensorId}/readings` | Append a new reading (updates `currentValue`) |

### Package Structure

```
com.example.app
    RestApplication.java              — JAX-RS entry point, @ApplicationPath("/api/v1")

com.example.model
    Room.java, Sensor.java, SensorReading.java
    BaseModel.java, ErrorMessage.java
    Teacher.java, Student.java, Module.java   — template classes (retained)

com.example.dao
    RoomDAO.java                      — ConcurrentHashMap<String, Room>
    SensorDAO.java                    — ConcurrentHashMap<String, Sensor>
    SensorReadingDAO.java             — Map<String, List<SensorReading>>
    GenericDAO.java, MockDatabase.java         — template DAOs (retained)

com.example.resource
    DiscoveryResource.java            — GET /api/v1
    SensorRoom.java                   — /rooms
    SensorResource.java               — /sensors + sub-resource locator
    SensorReadingResource.java        — /sensors/{id}/readings (via locator)
    TeacherResource.java, StudentResource.java, ModuleResource.java   — template resources

com.example.exception
    DataNotFoundException + mapper            — HTTP 404
    RoomNotEmptyException + mapper            — HTTP 409
    LinkedResourceNotFoundException + mapper  — HTTP 422
    SensorUnavailableException + mapper       — HTTP 403
    GenericExceptionMapper                    — HTTP 500 catch-all

com.example.filter
    LoggingFilter.java                — logs method, URI, and final status
```

---

## 2. Build & Launch Instructions

### Prerequisites

- **JDK 11 or higher** 
- **Apache Maven 3.6+** 
- **Apache Tomcat 9** 
  
### Step-by-Step: Build and Launch with NetBeans

1. **Copy the link below:**

```
https://github.com/Saarwarr/Client-Server-Courework.git
```

2. **Clone the project in NetBeans:**
   Team → Git → Clone

3. **Copy the link to clone the repo:**
   User and password can be left empty. Avoid destination folder being into onedrive as it may not work.

4. **Set up and finish cloning:**
   Tick on the main button and press finish. The code should be all there. After clean and build project.

5. **Set up Apache Tomcat server**
   On the `services` tab under `servers` create an `apache Tomcat or TomEE` server.
   Locate the   `apache-tomcat-9.0.100` in your files and set it as the server location for the project.
   Set appropriate credentials and press `finish` and should be set up to run.

6. **Verify the server is up:**
   The web hou should be ready to run. Press `clean and build` and then `run project`. Navigate to `http://localhost:8080/StudentApiDAO/api/v1` in a browser it will open by itself.

## 3. Sample API Interactions - Curl Commands

All commands below are for the Windows Command Prompt (`cmd`) through the windows terminal.

### 1. Discovery endpoint — API metadata with HATEOAS links

```cmd
curl http://localhost:8080/StudentApiDAO/api/v1
```
Output:
```
{"apiName":"Smart Campus Sensor & Room Management API","version":"v1","status":"operational","contact":{"name":"Smart Campus Admin","email":"[email protected]","documentation":"https://myuniversity.edu/api/docs"},"resources":{"self":"http://localhost:8080/StudentApiDAO/api/v1/","rooms":"http://localhost:8080/StudentApiDAO/api/v1/rooms","sensors":"http://localhost:8080/StudentApiDAO/api/v1/sensors"}}
```

### 2. List all sensors, optionally filtered by type

List every sensor in the system:

```cmd
curl http://localhost:8080/StudentApiDAO/api/v1/sensors
```
Output:
```
[{"id":"OCC-001","type":"Occupancy","status":"MAINTENANCE","currentValue":0.0,"roomId":"ENG-110"},{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","currentValue":21.5,"roomId":"LIB-301"},{"id":"CO2-001","type":"CO2","status":"ACTIVE","currentValue":420.0,"roomId":"LIB-301"}]
```

Filter sensors by type using a query parameter:

```cmd
curl "http://localhost:8080/StudentApiDAO/api/v1/sensors?type=CO2"
```
Output:
```
[{"id":"CO2-001","type":"CO2","status":"ACTIVE","currentValue":420.0,"roomId":"LIB-301"}]
```

### 3. List all rooms with 2 way sensor links

```cmd
curl http://localhost:8080/StudentApiDAO/api/v1/rooms
```

Output:
```
[{"id":"CAF-101","name":"Main Cafeteria","capacity":120,"sensorIds":[]},{"id":"ENG-110","name":"Engineering Lab","capacity":25,"sensorIds":["OCC-001"]},{"id":"LIB-301","name":"Library Quiet Study","capacity":40,"sensorIds":["TEMP-001","CO2-001"]}]
```

### 4. Append a new sensor reading

```cmd
curl -i -X POST http://localhost:8080/StudentApiDAO/api/v1/sensors/TEMP-001/readings -H "Content-Type: application/json" -d "{\"value\":22.8}"
```
Output:
```
"
HTTP/1.1 201
Content-Type: application/json
Content-Length: 84
Date: Thu, 23 Apr 2026 18:45:50 GMT

{"id":"c446179a-b069-4e91-8857-79fdc5feab7f","timestamp":1776969950483,"value":22.8}"
HTTP/1.1 201
Content-Type: application/json
Content-Length: 84
Date: Thu, 23 Apr 2026 18:45:50 GMT

{"id":"c446179a-b069-4e91-8857-79fdc5feab7f","timestamp":1776969950483,"value":22.8}
```

### 5. Delete a room with active sensors — triggers the 409 safety rule

```cmd
curl -i -X DELETE http://localhost:8080/StudentApiDAO/api/v1/rooms/LIB-301
```
Output:
```
HTTP/1.1 409
Content-Type: application/json
Content-Length: 241
Date: Thu, 23 Apr 2026 18:47:13 GMT

{"errorMessage":"Room LIB-301 cannot be deleted: the room is currently occupied by 2 active hardware sensor(s). Remove or reassign the sensors first.","errorCode":409,"documentation":"https://myuniversity.edu/api/docs/errors#room-not-empty"}
```
---

## 4. Report — Answers to Coursework Questions


### Part 1 — Service Architecture & Setup

#### Q1.1 — Default lifecycle of a JAX-RS Resource class, and its implications for in-memory data

By default, the JAX-RS runtime treats a resource class as **per-request**, not as a singleton. This means a fresh instance of the resource class (e.g. `DiscoveryResource`, `SensorResource`) is instantiated for every incoming HTTP request, its handler method is invoked, and the instance is discarded once the response is sent. This design is a deliberate expression of REST's statelessness principle and it isolates requests from each other so that instance-level fields cannot leak data between concurrent clients.

However, statelessness at the resource level does **not** mean the application itself has no state. In this coursework that store is the static `ConcurrentHashMap` structures inside `RoomDAO`, `SensorDAO`, and `SensorReadingDAO`, which are shared across every per-request resource instance. Because multiple HTTP requests arrive concurrently on different worker threads of the servlet container, and each thread gets its own resource instance but all of them read and write the same underlying maps, this creates a classic multi-threaded shared-state problem.



#### Q1.2 — Hypermedia / HATEOAS benefits over static documentation

HATEOAS (Hypermedia As The Engine Of Application State) is a hallmark of advanced REST design because it treats the API response itself as the primary source of truth about what a client can do next. Instead of a human developer reading static documentation to learn the URL for fetching rooms and then hand-coding `GET /api/v1/rooms` into their client, the Discovery response **tells** the client `{ "rooms": "http://localhost:8080/StudentApiDAO/api/v1/rooms" }`, and the client simply follows that link.

The benefits for client developers can be quite significant. The client becomes **URL-agnostic**: it doesn't hard-code any path except the single root entry point, and all other URLs are discovered at runtime. If the server's host, port, context path, or versioning scheme changes, clients written against the Discovery response continue working without modification, because the new URLs are delivered with every response. Static documentation in contrast goes stale the moment infrastructure changes, and every client ever written needs to be updated.

HATEOAS provides **implicit versioning and capability discovery**. A client can look at the returned `resources` map and know immediately what collections are available. If a future version of the API adds `/api/v1/alerts`, existing clients need no modification to be told about the new endpoint this is because they simply see an extra key in the map. Conversely, if an endpoint is deprecated, removing its link signals to the client that the capability is gone. 


### Part 2 — Room Management

#### Q2.1 — Returning IDs vs full Room objects

When `GET /api/v1/rooms` returns the full Room object for every room, clients receive the complete state in a single round-trip. The alternative — returning only IDs, e.g. `["LIB-301", "ENG-110", …]` — forces the client to issue a follow-up `GET /api/v1/rooms/{id}` for each room it actually wants to display. On a campus with thousands of rooms, this becomes the classic "N+1 query" problem: one request for the list plus N requests for the details.

**Network bandwidth:** Returning full objects concentrates all the data into one response, which is efficient when the client genuinely needs most fields (e.g. a facilities dashboard showing name and capacity). Conversely, full objects waste bandwidth when the client only needs IDs (e.g. a validator checking that a room exists). The `sensorIds` array also grows unbounded as sensors are added — a room with 200 sensors returned in a list of 5,000 rooms produces a very large payload even though each individual room object is small. In practice, hybrid strategies address this: return summaries in list views (id, name, capacity) and full objects only on `GET /{id}`, or support a `?fields=` query parameter so clients declare exactly what they need.

**Client-side processing:** Receiving full objects lets a client render a table of rooms immediately with no additional work. Receiving only IDs forces the client to manage concurrent requests, aggregate their responses, handle partial failures (what if one of the N follow-up calls returns 404?), and maintain loading states across an unpredictable number of in-flight requests. This is significantly more complex and is a leading cause of janky user interfaces on mobile clients where connections are high-latency.

For this coursework the choice is full objects because rooms are moderately sized, facility-management clients almost always need the name and capacity alongside the ID, and the simplicity benefit outweighs the bandwidth cost at campus scale.

#### Q2.2 — Is DELETE idempotent in my implementation?

Idempotency means that issuing the same request multiple times has the same effect on server state as issuing it once. The HTTP specification classifies DELETE as idempotent, though it deliberately varies the response by request.

Consider a client that sends `DELETE /api/v1/rooms/LIB-301` three times in quick succession:

1. **First request:** The room exists and has no sensors, so it is removed from the `ConcurrentHashMap` and the client receives `204 No Content`.
2. **Second request:** The room no longer exists. `roomDAO.getById("LIB-301")` returns `null`, so the handler throws `DataNotFoundException` and the client receives `404 Not Found`.
3. **Third request:** Identical outcome to the second — the room is still gone, so another `404 Not Found` is returned.

After any of these calls, the server state is identical: room `LIB-301` is absent from the store. That is the precise definition of idempotency being repeated identical requests that do not progressively mutate server state.


### Part 3 — Sensor Operations & Linking

#### Q3.1 — What happens if a client sends the wrong `Content-Type`?

If a client sends `Content-Type: text/plain` or `application/xml` but no other method at the same path accepts that media type, the JAX-RS runtime performs the match, finds no viable candidate, and short-circuits before my handler code ever executes. The response is **HTTP 415 Unsupported Media Type**, with an empty body.

#### Q3.2 — Why `@QueryParam` beats a path-based filter for collections

Both designs are technically implementable in JAX-RS.

First, **query parameters are optional and composable; path segments are positional and required**. The URL `/api/v1/sensors` is a well-defined resource collection on its own, and `?type=CO2` is an optional modifier applied *to* that collection. Under the path-based design `/api/v1/sensors/type/CO2`, there is no clean URL for "all sensors regardless of type" — you'd either need a special value like `/sensors/type/all` (which is awkward) or a completely separate endpoint, duplicating what `/sensors` already does. Query parameters let one endpoint serve both "all" and "filtered by X" without duplication. My implementation demonstrates this: the same `getAllSensors(String type)` handles both `GET /sensors` and `GET /sensors?type=CO2` by checking whether `type` is null or blank.

Second, **query parameters compose naturally for multi-criterion filtering**. Adding a second filter (say, status) is just `?type=CO2&status=ACTIVE`. Under the path-based design, you'd need to invent path conventions like `/sensors/type/CO2/status/ACTIVE`, and now the order matters — is `/sensors/status/ACTIVE/type/CO2` the same resource or a different one? Query parameters are order-independent key-value pairs, which avoids this ambiguity entirely. Frameworks, caching proxies, and URL-generation libraries all understand this convention.

Third, **semantics are preserved**. In REST's resource-oriented worldview, the path identifies *a resource*; the query string describes *how to represent or filter it*. `/sensors` is the resource "the collection of all sensors". `?type=CO2` is a view/projection of that resource. A path like `/sensors/type/CO2` misleadingly suggests that "CO2-typed sensors" is a first-class resource of its own, which invites the client to ask "what's `/sensors/type/CO2/status/`? Is `type` a sub-resource collection with CO2 as a member?" The URL hierarchy stops reflecting the actual data model.

Fourth, **caching and idempotency behave correctly**. HTTP caches key responses on the full URL including the query string, and any `GET` with the same `?type=X` gets the same cached response. But the entire `/sensors` collection can also be cached and invalidated as a unit when any sensor changes. Under the path-based design, the cache sees `/sensors/type/CO2` and `/sensors/type/Temperature` as unrelated URLs even though they are views of the same underlying resource, making cache invalidation harder to reason about.

The path-based approach is valid for genuine sub-resources — `/rooms/{id}/sensors` *is* a meaningful hierarchy, because the sensors belong to a specific room. But filtering by an attribute of the resource itself belongs in the query string.

### Part 4 — Deep Nesting with Sub-Resources

#### Q4.1 — Architectural benefits of the Sub-Resource Locator pattern

The Sub-Resource Locator pattern delegates part of a URL path to a separate resource class, rather than handling every nested path in one controller. The Week 5 slides captures the idea with an `OrderResource` containing an `@Path("/items/{itemId}")` locator that returns an `ItemResource` instance. In the coursework the same pattern applies: `SensorResource` delegates `{sensorId}/readings` to a dedicated `SensorReadingResource`. The benefits are substantial and compound as the API grows.

This approach has several big advantages:

Each class has one clear job. `SensorResource` manages sensor data (creating, filtering, linking to rooms). `SensorReadingResource` only deals with reading history and updating the sensor's latest value. These are two different jobs, so they live in two different classes. If everything were in one class, it would quickly grow to hundreds of lines covering unrelated tasks — harder to read, harder to maintain.
Code stays short and focused.
No repeated code. Every method in the sub-resource can then use that sensor directly. If I had kept everything in one class, every single method would need to look up the sensor again and check whether it exists which leads to repetitive work that invites bugs.
In summary: a single monolithic class works for a small API but quickly becomes unmanageable. The Sub-Resource Locator pattern costs one extra class per nesting level but gives you a codebase that's small, focused, testable, and naturally organised around the domain.

### Part 5 — Advanced Error Handling, Exception Mapping & Logging

#### Q5.1 — Why HTTP 422 over 404 for a missing reference inside a valid payload

HTTP status codes communicate not just "something went wrong" but **what kind of thing went wrong**, and the difference between 404 and 422 is a difference in where the failure lives. Getting this right matters because clients, caches, proxies, and monitoring tools all make decisions based on status codes.

**404 Not Found** is about the resource identified by the URL itself. It works like this: "the URL you asked for does not correspond to any resource I know about." It is a statement about the request line, the method and the URI. 

**422 Unprocessable Entity** is about the request *body*. The semantics are: The offending resource in the 422 case is not the one you are creating — it is a *reference* to a different resource embedded inside the payload. In our scenario, the client POSTs to `/api/v1/sensors`. That URL exists, the handler is wired up, the Jackson reader successfully deserializes the JSON into a `Sensor` object — everything up to that point is fine. The failure happens only when our business logic inspects the `roomId` field and discovers it points at a room that is not in the system.

404 is for URLs that don't exist and 422 is for payloads that reference things which don't exist. They describe failures in different parts of the HTTP message, and using the right one is how you signal precisely what happened to every consumer of your API, human or machine.

#### Q5.2 — Cybersecurity risks of leaking Java stack traces

A raw Java stack trace is one of the richest pieces of reconnaissance data an API can accidentally hand to an attacker. The brief frames the API as "leak-proof" for exactly this reason: a single unhandled `NullPointerException` that reaches the client as plain text can disclose information it took the application the entire startup cycle to assemble. The risks fall into several overlapping categories.

 Additional information which could be leaked include whatever server and frameworks that are being used. These contain vital information to the attacker as it could potentially allow them to find errors and weaknesses within the application. 
 
#### Q5.3 — Why JAX-RS filters instead of manual `Logger.info()` calls?

JAX-RS is better for reducing code duplication and contributes towards a more clear code structure.

---
