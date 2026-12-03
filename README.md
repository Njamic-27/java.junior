# Restaurant Orders API

Abysalto technical assignment (Junior Backend Developer): a restaurant order management module
built on top of the provided Spring Boot skeleton.

## Requirements

- JDK 17 or newer (`JAVA_HOME` must point to it)
- No Maven installation needed: the project ships with the Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Build

```bash
./mvnw clean install        # Linux / macOS / Git Bash
mvnw.cmd clean install      # Windows (cmd / PowerShell)
```

This compiles the project and runs all tests.

## Run

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080` with an in-memory H2 database,
so all data is reset on every restart. Tables are created from `src/main/resources/schema.sql`
and filled with sample data from `src/main/resources/data.sql` on startup.

| What       | URL                                           | Credentials         |
|------------|-----------------------------------------------|---------------------|
| Swagger UI | http://localhost:8080/swagger-ui/index.html   | none                |
| Orders API | http://localhost:8080/api/orders              | `user` / `password` |
| Buyers UI  | http://localhost:8080/buyer/                  | `user` / `password` |
| Health     | http://localhost:8080/actuator/health         | `user` / `password` |

The API uses HTTP Basic authentication. Swagger UI itself is public; the first "Try it out" call
makes the browser ask for the credentials above.

## Orders API

| Requirement                 | Endpoint                                                                 |
|-----------------------------|--------------------------------------------------------------------------|
| Add new orders              | `POST /api/orders` returns `201 Created` with a `Location` header         |
| View existing orders        | `GET /api/orders`, `GET /api/orders/{orderNr}`                             |
| Change order status         | `PATCH /api/orders/{orderNr}/status`                                      |
| Calculate the order total   | `totalPrice` (and `lineTotal` per item) is calculated when an order is created |
| Sort orders by total amount | `GET /api/orders?sort=ASC` or `?sort=DESC` (default `DESC`)               |

Order statuses: `WAITING_FOR_CONFIRMATION` (every new order), `PREPARING`, `DONE`.
Payment options: `CASH`, `CARD_UPFRONT`, `CARD_ON_DELIVERY`.

The sample data contains 5 buyers (ids 1-5) and 4 orders.

### Examples

Create an order:

```bash
curl -u user:password -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
        "buyerId": 4,
        "paymentOption": "CARD_ON_DELIVERY",
        "deliveryAddress": { "city": "Corellia", "street": "Hangar Street", "homeNumber": "94" },
        "contactNumber": "+385 91 444 4444",
        "note": "Leave it at the door",
        "currency": "EUR",
        "items": [
          { "name": "Margherita pizza", "quantity": 2, "price": 8.50 },
          { "name": "Lemonade", "quantity": 3, "price": 3.20 }
        ]
      }'
```

```json
{
  "orderNr": 5,
  "buyerName": "Han Solo",
  "status": "WAITING_FOR_CONFIRMATION",
  "orderTime": "2026-12-03T11:20:41.123",
  "paymentOption": "CARD_ON_DELIVERY",
  "deliveryAddress": { "city": "Corellia", "street": "Hangar Street", "homeNumber": "94" },
  "contactNumber": "+385 91 444 4444",
  "note": "Leave it at the door",
  "items": [
    { "name": "Margherita pizza", "quantity": 2, "price": 8.50, "lineTotal": 17.00 },
    { "name": "Lemonade", "quantity": 3, "price": 3.20, "lineTotal": 9.60 }
  ],
  "totalPrice": 26.60,
  "currency": "EUR"
}
```

List orders sorted by total amount, cheapest first:

```bash
curl -u user:password "http://localhost:8080/api/orders?sort=ASC"
```

Get one order:

```bash
curl -u user:password http://localhost:8080/api/orders/5
```

Change the status of an order:

```bash
curl -u user:password -X PATCH http://localhost:8080/api/orders/5/status \
  -H "Content-Type: application/json" \
  -d '{ "status": "PREPARING" }'
```

### Errors

Errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details
(`application/problem+json`): `400` for invalid input, `404` for an unknown order or buyer.
Validation errors list every invalid field:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Request validation failed",
  "instance": "/api/orders",
  "errors": {
    "currency": "must be a 3-letter ISO 4217 code, e.g. EUR",
    "items[0].quantity": "must be greater than 0"
  }
}
```

## Tech stack

Java 17, Spring Boot 3.4, Spring Data JDBC, H2, Spring Security, Thymeleaf, springdoc-openapi, Lombok.
