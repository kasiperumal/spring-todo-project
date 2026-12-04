# spring-todo-project

A ToDo microservice with CRUD operations.

Built with Java 21, Spring Boot 4.2, Spring Data JPA (H2), Actuator, Gradle 9 and Karate 1.5.

## Run

You need JDK 21. The Gradle wrapper downloads everything else.

```sh
./gradlew bootRun
```

The service listens on <http://localhost:8080>. To build and run the jar instead:

```sh
./gradlew bootJar
java -jar build/libs/spring-todo-project-0.0.1-SNAPSHOT.jar --server.port=8080
```

## API

| Method | Path | Does | Success | Errors |
| --- | --- | --- | --- | --- |
| `POST` | `/api/todos` | Create | 201, with `Location` | 400 |
| `GET` | `/api/todos` | List (`?completed=true/false`, `?overdue=true/false` to filter) | 200 | 400 |
| `GET` | `/api/todos/{id}` | Read | 200 | 404 |
| `PUT` | `/api/todos/{id}` | Replace | 200 | 400, 404 |
| `DELETE` | `/api/todos/{id}` | Delete | 204 | 404 |

A request body:

```json
{ "title": "Buy milk", "description": "Two litres", "completed": false, "dueDate": "2025-12-31" }
```

`title` is required (200 characters at most). `description` is optional (2000 at most). `completed` defaults to `false`. `PUT` replaces the whole todo, so an omitted `description` or `dueDate` is cleared.

### Due dates

`dueDate` is an optional calendar date in `YYYY-MM-DD` format. When set, the response also includes a computed `overdue` boolean:

- `overdue` is `true` only when the todo is not completed and its `dueDate` is before today (UTC).
- A todo due today is **not** overdue.
- Clients cannot set `overdue`; it is always computed.

**Filtering by overdue:**

```
GET /api/todos?overdue=true        # only overdue todos
GET /api/todos?overdue=false       # only non-overdue todos
GET /api/todos?overdue=false&completed=false  # open todos that are not yet late
```

Both `overdue` and `completed` filters can be combined. A non-boolean value for `overdue` returns `400`.

Errors are returned as [problem details](https://www.rfc-editor.org/rfc/rfc9457). Validation errors list each field under `errors`.

```sh
curl -i -X POST http://localhost:8080/api/todos \
  -H 'Content-Type: application/json' -d '{"title":"Buy milk"}'
curl http://localhost:8080/api/todos
curl -X PUT http://localhost:8080/api/todos/1 \
  -H 'Content-Type: application/json' -d '{"title":"Buy milk","completed":true}'
curl -i -X DELETE http://localhost:8080/api/todos/1
```

## Actuator

- `GET /actuator/health` (also `/liveness` and `/readiness`)
- `GET /actuator/info`

No other endpoints are exposed.

## Test

```sh
./gradlew build
```

This runs the JUnit tests and the Karate scenarios. For Karate, it starts the application on a free port.

To run Karate against an application that is already running:

```sh
./gradlew test --rerun-tasks -DbaseUrl=http://localhost:8080
```

- Scenarios: `src/test/resources/karate/`
- Report: `build/karate-reports/karate-summary.html`

The scenarios create and delete their own todos, so they can run against an instance that holds data.

## Data

H2 runs in memory, so todos are lost on restart. To keep them in a file:

```sh
TODO_DB_URL=jdbc:h2:file:./data/todos ./gradlew bootRun
```

## Not included

This service has no authentication. Add it before exposing the service beyond your own machine.
