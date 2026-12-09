# Student Management

A small REST API for managing students, built with Spring Boot and PostgreSQL.
It exposes CRUD operations on a single `Student` resource under `/students`.

This repository contains the backend only; there is no frontend in it.
CORS is configurable so a separate frontend (for example one running on
`http://localhost:4200`) can call the API from a browser.

## Tech stack

- Java 17
- Spring Boot 3.5 (Spring Web, Spring Data JPA, Bean Validation)
- Hibernate ORM 6
- PostgreSQL (runtime), H2 (tests only)
- Lombok
- Maven

## Requirements

- JDK 17 or newer
- Maven 3.9+
- PostgreSQL 13+ (any recent version should work)

## Configuration

All settings live in `src/main/resources/application.properties` and can be
overridden with environment variables:

| Variable               | Default                                       | Description                                                   |
|------------------------|-----------------------------------------------|---------------------------------------------------------------|
| `DB_URL`               | `jdbc:postgresql://localhost:5432/student_man` | JDBC URL of the database                                      |
| `DB_USERNAME`          | `postgres`                                    | Database user                                                 |
| `DB_PASSWORD`          | *(empty)*                                     | Database password                                             |
| `DDL_AUTO`             | `update`                                      | Hibernate schema mode (`update`, `validate`, `none`, ...)     |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200`                       | Comma separated origins allowed to call the API; empty disables CORS |
| `SEED_DEMO_DATA`       | `true`                                        | Insert two demo students on startup if the table is empty     |

### Profiles

- **default** - keeps the schema and data between restarts (`ddl-auto=update`).
- **dev** - recreates the schema on every start (`create-drop`) and logs SQL.
  Enable it with `SPRING_PROFILES_ACTIVE=dev` or `-Dspring-boot.run.profiles=dev`.

For production you will usually want `DDL_AUTO=validate` (or a migration tool)
and `SEED_DEMO_DATA=false`.

## Getting started

1. Create the database:

   ```sh
   createdb -U postgres student_man
   ```

2. Clone and run the application:

   ```sh
   git clone https://github.com/AnimusXov/StudentManagement.git
   cd StudentManagement
   export DB_PASSWORD=your-password
   mvn spring-boot:run
   ```

   On Windows PowerShell use `$env:DB_PASSWORD = "your-password"` instead of `export`.

The API is now available at `http://localhost:8080/students`.

To build an executable jar instead:

```sh
mvn package
java -jar target/student-0.0.1-SNAPSHOT.jar
```

## API

Base path: `/students`. Requests and responses use JSON.

### Student object

| Field     | Type              | Notes                                                    |
|-----------|-------------------|----------------------------------------------------------|
| `id`      | number            | Read-only, assigned by the server                        |
| `name`    | string            | Required, not blank, max 100 characters                  |
| `surname` | string            | Required, not blank, max 100 characters                  |
| `email`   | string            | Required, valid e-mail, unique                           |
| `dob`     | string (`YYYY-MM-DD`) | Required, date of birth, must be in the past         |
| `age`     | number            | Read-only, computed from `dob`                           |

### Endpoints

| Method   | Path              | Description                          | Success          | Errors              |
|----------|-------------------|--------------------------------------|------------------|---------------------|
| `GET`    | `/students`       | List all students (ordered by id)    | `200 OK`         |                     |
| `GET`    | `/students/{id}`  | Get one student                      | `200 OK`         | `400`, `404`        |
| `POST`   | `/students`       | Create a student                     | `201 Created`    | `400`, `409`        |
| `PUT`    | `/students/{id}`  | Update a student (partial)           | `200 OK`         | `400`, `404`, `409` |
| `DELETE` | `/students/{id}`  | Delete one student                   | `204 No Content` | `400`, `404`        |
| `DELETE` | `/students`       | Delete all students                  | `204 No Content` |                     |

### Examples

**Create a student**

```sh
curl -i -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Anna","surname":"Nowak","email":"anna.nowak@mail.com","dob":"2001-02-03"}'
```

```http
HTTP/1.1 201 Created
Location: http://localhost:8080/students/3
Content-Type: application/json

{"id":3,"name":"Anna","surname":"Nowak","email":"anna.nowak@mail.com","dob":"2001-02-03","age":25}
```

Any `id` or `age` sent in the request body is ignored.

**List students**

```sh
curl http://localhost:8080/students
```

```json
[
  {"id":1,"name":"Jan","surname":"Kowalski","email":"jan.kowalski@mail.com","dob":"1998-04-11","age":28},
  {"id":2,"name":"Kamil","surname":"Nowak","email":"kamil.nowak@mail.com","dob":"2000-04-15","age":26}
]
```

**Update a student**

`PUT` performs a partial update: only the fields present in the body are
changed, everything else keeps its current value.

```sh
curl -X PUT http://localhost:8080/students/1 \
  -H "Content-Type: application/json" \
  -d '{"email":"jan.k@mail.com","dob":"1998-04-12"}'
```

The response contains the updated student.

**Delete**

```sh
curl -i -X DELETE http://localhost:8080/students/1   # 204, or 404 if it does not exist
curl -i -X DELETE http://localhost:8080/students     # 204, removes every student
```

### Error responses

Errors are returned as [RFC 7807](https://www.rfc-editor.org/rfc/rfc7807)
problem details (`Content-Type: application/problem+json`).

| Status            | When                                                                 |
|-------------------|----------------------------------------------------------------------|
| `400 Bad Request` | Validation failed, malformed JSON, or a non-numeric id in the path   |
| `404 Not Found`   | No student with the given id                                         |
| `409 Conflict`    | The e-mail address is already used by another student               |

Not found:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Student with id 42 does not exist",
  "instance": "/students/42"
}
```

Validation error (the `errors` object maps each invalid field to a message):

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "instance": "/students",
  "errors": {
    "email": "must be a well-formed email address",
    "dob": "must be a past date"
  }
}
```

## Running the tests

```sh
mvn verify
```

The tests use an in-memory H2 database, so no PostgreSQL instance is needed.
They include unit tests for `StudentService` and MockMvc tests that exercise
the HTTP API end to end.

## Project structure

```
src/main/java/com/lh/student
├── configuration   CORS setup and demo data seeding
├── controller      REST controller for /students
├── dto             Request body for updates
├── exception       Custom exceptions and the global error handler
├── model           Student JPA entity
├── repository      Spring Data repository
└── service         Business logic (e-mail uniqueness, partial updates)
```

## License

Distributed under the MIT License. See [`LICENSE.txt`](LICENSE.txt) for details.
