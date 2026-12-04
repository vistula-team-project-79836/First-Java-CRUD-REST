# First-Java-CRUD-REST

Simple Spring Boot application for managing customers.
It has a small web page (GUI) and a REST API. Both of them use the same database,
so if you add a customer on the page you will also see it in the API and the other way.

**Student ID:** 79836

## Technologies

- Java 17
- Spring Boot 3.5 (Web, Data JPA, Validation, Thymeleaf)
- H2 in-memory database
- Maven (wrapper included, no need to install Maven)
- JUnit + MockMvc for tests

## Project structure

```
src/main/java/com/vistula/crud
├── FirstJavaCrudRestApplication.java   - main class, starts the app
├── model/Customer.java                 - entity (id, firstName, lastName, email)
├── repository/CustomerRepository.java  - access to database (Spring Data JPA)
├── service/CustomerService.java        - CRUD logic, used by GUI and REST
└── controller
    ├── CustomerRestController.java     - REST API /api/customers
    ├── InfoController.java             - GET /api/info
    ├── ApiErrorHandler.java            - returns 400 with JSON message
    └── CustomerPageController.java     - web page (GUI)
```

Flow of a request: `Controller -> Service -> Repository -> H2 database`.

Start data is loaded from `src/main/resources/data.sql` (4 customers).
The database is in memory, so after restart the data is back to the start state.

## How to run

You need **JDK 17** (or newer).

Windows:
```
mvnw.cmd spring-boot:run
```

Linux / macOS:
```
./mvnw spring-boot:run
```

Or open the project in IntelliJ IDEA and run `FirstJavaCrudRestApplication`.

After start:
- GUI: http://localhost:8080
- REST API: http://localhost:8080/api/customers
- H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:customersdb`, user `sa`, no password)

If port 8080 is already used, change `server.port` in `application.properties`
or run `mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

Run tests:
```
mvnw.cmd test
```

## API endpoints

| Method | Endpoint                       | Description                     | Status codes  |
|--------|--------------------------------|---------------------------------|---------------|
| GET    | `/api/customers`               | Return all customers            | 200           |
| GET    | `/api/customers?name=John`     | Filter by first or last name    | 200           |
| GET    | `/api/customers/{id}`          | Return one customer             | 200, 404, 400 |
| POST   | `/api/customers`               | Create customer                 | 201, 400      |
| PUT    | `/api/customers/{id}`          | Update customer                 | 200, 400, 404 |
| DELETE | `/api/customers/{id}`          | Delete customer                 | 204, 404      |
| GET    | `/api/info`                    | Student ID, app name, version   | 200           |
| GET    | `/api/customers/statistics`    | Number of customers (by partner)| 200           |

Filter by name is not case sensitive and also finds part of the name
(`?name=john` returns "John" and "Johnny").

Validation rules for POST and PUT: `firstName`, `lastName` and `email` cannot be empty,
`email` must be a correct email. If not, the API returns `400 Bad Request`:

```json
{
  "error" : "Validation failed",
  "fields" : {
    "firstName" : "First name is required",
    "email" : "Email is not valid"
  },
  "status" : 400
}
```

## Example requests (curl)

Get all customers:
```
curl http://localhost:8080/api/customers
```

Get customer by id:
```
curl http://localhost:8080/api/customers/1
```

Filter by name:
```
curl "http://localhost:8080/api/customers?name=John"
```

Create customer:
```
curl -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d "{\"firstName\":\"Maria\",\"lastName\":\"Wisniewska\",\"email\":\"maria@example.com\"}"
```

Response `201 Created`:
```json
{
  "id" : 5,
  "firstName" : "Maria",
  "lastName" : "Wisniewska",
  "email" : "maria@example.com"
}
```

Update customer:
```
curl -X PUT http://localhost:8080/api/customers/1 -H "Content-Type: application/json" -d "{\"firstName\":\"John\",\"lastName\":\"Smith\",\"email\":\"john.new@example.com\"}"
```

Delete customer (returns `204 No Content`):
```
curl -X DELETE http://localhost:8080/api/customers/3
```

Customer that does not exist (returns `404 Not Found`):
```
curl -i http://localhost:8080/api/customers/999
```

App info:
```
curl http://localhost:8080/api/info
```
```json
{
  "studentId" : "79836",
  "applicationName" : "First-Java-CRUD-REST",
  "version" : "1.0.0"
}
```

Statistics (endpoint added by my partner, student ID 79831):
```
curl http://localhost:8080/api/customers/statistics
```
```json
{
  "totalCustomers" : 4,
  "contributorStudentId" : "79831"
}
```

All these requests are also in the file `requests.http` (can be run from IntelliJ IDEA).

## Screenshots

Screenshots from testing are in the [doc](doc) folder.

## Pull Requests

- Partner's PR merged into my repository (statistics endpoint): https://github.com/vistula-team-project-79836/First-Java-CRUD-REST/pull/1
- My PR merged into partner's repository: https://github.com/vistula-team-project-79831/First-Java-CRUD-REST/pull/1
