# Restaurant Orders API

Abysalto technical assignment (Junior Backend Developer): a restaurant order management module
built on top of the provided Spring Boot skeleton.

## Running the application

There are two ways to run it. Both start the same application on `http://localhost:8080`
with an in-memory H2 database, so all data is reset on every restart. Tables are created from
`src/main/resources/schema.sql` and filled with sample data from `src/main/resources/data.sql` on startup.

First get the code:

```bash
git clone https://github.com/Njamic-27/java.junior.git
cd java.junior
```

### Option 1: with Java

Requirements:
- JDK 17 or newer (`JAVA_HOME` must point to it)
- No Maven installation needed: the project ships with the Maven Wrapper (`mvnw` / `mvnw.cmd`)

```bash
./mvnw spring-boot:run      # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run    # Windows (cmd / PowerShell)
```

To build the project and run all tests:

```bash
./mvnw clean install        # Linux / macOS / Git Bash
mvnw.cmd clean install      # Windows (cmd / PowerShell)
```

### Option 2: with Docker (no Java needed)

Requirements: [Docker](https://docs.docker.com/get-docker/).

```bash
docker build -t restaurant-orders .
docker run --rm -p 8080:8080 restaurant-orders
```

`docker build` compiles the application inside a container (the first build downloads Java and the
dependencies and takes a few minutes); `docker run` starts it, and `Ctrl+C` stops it. Tests are not run
during the image build; run them with option 1.

### After starting

| What       | URL                                           | Credentials         |
|------------|-----------------------------------------------|---------------------|
| Swagger UI | http://localhost:8080/swagger-ui/index.html   | none                |
| Orders UI  | http://localhost:8080/ (login, then /orders)  | `user` / `password` |
| Orders API | http://localhost:8080/api/orders              | `user` / `password` |
| Buyers UI  | http://localhost:8080/buyer/                  | `user` / `password` |
| Health     | http://localhost:8080/actuator/health         | `user` / `password` |

The pages use a login form (`/login`, with a Log out button in the navigation), the API uses
HTTP Basic authentication. Swagger UI itself is public; the first "Try it out" call makes the browser
ask for the credentials above.

## Orders API

| Requirement                 | Endpoint                                                                 |
|-----------------------------|--------------------------------------------------------------------------|
| Add new orders              | `POST /api/orders` returns `201 Created` with a `Location` header         |
| View existing orders        | `GET /api/orders`, `GET /api/orders/{orderNr}`                             |
| Change order status         | `PATCH /api/orders/{orderNr}/status`                                      |
| Calculate the order total   | `totalPrice` (and `lineTotal` per item) is calculated when an order is created |
| Sort orders by total amount | `GET /api/orders?sort=ASC` or `?sort=DESC` (default `DESC`)               |
| Sort by other columns (extra) | `GET /api/orders?sortBy=BUYER&sort=ASC`                                 |
| Filter and search (extra)   | `GET /api/orders?status=PREPARING&paymentOption=CASH&buyer=han&from=2026-12-01&to=2026-12-03&minTotal=10&maxTotal=50` |

Order statuses move forward one step at a time; any other change is rejected with `409 Conflict`:

```
WAITING_FOR_CONFIRMATION  ->  PREPARING  ->  DONE
   (every new order)
```

Payment options: `CASH`, `CARD_UPFRONT`, `CARD_ON_DELIVERY`. The API and the database use these names;
the pages show readable labels ("Card on delivery", "Waiting for confirmation").

The sample data contains 5 buyers (ids 1-5) and 10 orders.

### Sorting and filtering

All query parameters of `GET /api/orders` are optional and can be combined:

| Parameter       | Meaning                                                                    |
|-----------------|----------------------------------------------------------------------------|
| `sortBy`        | `NUMBER`, `TIME`, `BUYER`, `STATUS`, `PAYMENT`, `ITEMS` or `TOTAL` (default) |
| `sort`          | `ASC` or `DESC` (default)                                                  |
| `status`        | only orders with one of these statuses; repeat it to choose several (`status=PREPARING&status=DONE`) |
| `paymentOption` | only orders with one of these payment options; can be repeated like `status` |
| `buyer`         | part of the buyer's name, case insensitive (`han` finds Han Solo)          |
| `from`, `to`    | order date range, `yyyy-MM-dd`, both days included                         |
| `minTotal`, `maxTotal` | total amount range, both bounds included                            |

`STATUS` sorts in workflow order (waiting, preparing, done), `ITEMS` by the total quantity of all items.
An invalid value or a range whose lower bound is above the upper bound returns `400`.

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
  "orderNr": 11,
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
  "itemCount": 5,
  "totalPrice": 26.60,
  "currency": "EUR"
}
```

List orders sorted by total amount, cheapest first:

```bash
curl -u user:password "http://localhost:8080/api/orders?sort=ASC"
```

Only orders waiting for confirmation, most expensive first:

```bash
curl -u user:password "http://localhost:8080/api/orders?status=WAITING_FOR_CONFIRMATION&sort=DESC"
```

Orders that are being prepared or are done and paid in cash or by card upfront:

```bash
curl -u user:password "http://localhost:8080/api/orders?status=PREPARING&status=DONE&paymentOption=CASH&paymentOption=CARD_UPFRONT"
```

Orders of Anakin from 3 December onwards with a total of at least 20, oldest first:

```bash
curl -u user:password "http://localhost:8080/api/orders?buyer=anakin&from=2026-12-03&minTotal=20&sortBy=TIME&sort=ASC"
```

Get one order:

```bash
curl -u user:password http://localhost:8080/api/orders/11
```

Change the status of an order:

```bash
curl -u user:password -X PATCH http://localhost:8080/api/orders/11/status \
  -H "Content-Type: application/json" \
  -d '{ "status": "PREPARING" }'
```

### Errors

Errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details
(`application/problem+json`): `400` for invalid input, `404` for an unknown order or buyer,
`409` for a status change that is not allowed.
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

## Orders UI

Thymeleaf pages on top of the same `OrderManager` as the REST API, styled with Bootstrap 5:

- **`/orders`** - the order list
  - every column header sorts the list (order number, buyer, order time, status, payment, items, total);
    clicking the active column again reverses the direction
  - a filter panel: any number of statuses and payment options, buyer name, order date range and total range;
    filters are kept while sorting, **Clear** shows how many are active and removes them,
    an invalid range is highlighted in red
  - a row opens the order when clicked
  - status and payment choices apply as soon as they are clicked, and sorting and filtering replace
    the list in place (the page keeps its scroll position); the address bar is updated, so a filtered
    list can be bookmarked and Back works. Without JavaScript the same links and form load the page
- **`/orders/{orderNr}`** - order details: a progress bar of the status (waiting, preparing, done) with
  a button that moves the order to its next status, items with line totals and the total, delivery
  address, contact number, note and payment option
- **`/orders/new`** - the new order form: item rows are added and removed as needed and the total
  is shown while typing. Empty or invalid fields turn red with a message underneath, in the browser
  before the form is sent and again after the server has validated it with the same rules as the API
- **`/buyer/`** - buyers: list, add, update and delete (a buyer that still has orders is kept);
  first and last name are required
- **`/login`** - login page; a wrong username or password highlights the fields

## Project structure

```
src/main/java/hr/abysalto/hiring/api/junior
├── configuration   Spring Security, Swagger and web configuration
├── controller      OrderRestController (/api/orders), OrderViewController, BuyerController and LoginController (Thymeleaf), PingController
├── manager         service layer: OrderManager / OrderManagerImpl, BuyerManager / BuyerManagerImpl
├── repository      Spring Data JDBC repositories
├── model           domain model: Order (aggregate root), OrderItem, OrderStatus, PaymentOption, Buyer, BuyerAddress
├── dto             request/response records and their mapping, form objects of the Thymeleaf pages
└── exception       ResourceNotFoundException and GlobalExceptionHandler
src/main/resources
├── schema.sql      database schema
├── data.sql        sample data
├── templates       Thymeleaf pages and shared fragments (layout, sortable column header)
└── static          app.css (shared design) and app.js (form validation, item rows, confirmations)
```

A request flows `controller -> manager -> repository`. Controllers only translate HTTP to manager calls,
managers coordinate repositories and transactions, and business rules live in the domain model.

### Data model

```
buyer 1 ─── * orders * ─── 1 buyer_address (delivery address)
                │
                1
                │
                * order_item
```

An order references its buyer and delivery address by id, as in the provided skeleton.
Order items have no life of their own, so they are part of the order aggregate: Spring Data JDBC
saves and loads them together with the order (`@MappedCollection`).

## Design decisions

- **Behaviour lives in the domain model (OOP).** `OrderItem.lineTotal()` and `Order.calculateTotal()`
  calculate the totals. Items can only be added through `Order.addItem()`, which keeps the total in sync,
  `getItems()` is read-only and the status can only be changed through `Order.changeStatus()`,
  which only allows the transitions defined by `OrderStatus.canChangeTo()`.
  `OrderItem` is an immutable value object.
- **The total is calculated and stored.** It is calculated by the domain model when an order is created
  and stored in `total_price`, so orders can be sorted by total in the database (`ORDER BY`).
- **Searching in one SQL query.** Filtering and sorting are both done by the database. Sorting by the
  buyer's name needs a join and sorting by item count a subquery, which Spring Data derived queries cannot
  express, so `OrderRepository` has a custom fragment (`OrderSearchRepositoryImpl`) that builds the query
  from `OrderSearchCriteria`. Filter values are bound as parameters and `ORDER BY` is chosen from a fixed
  set of expressions, so user input never becomes SQL.
- **Sort and filter links are built in one place.** `OrderSearchCriteria` knows how to sort by another
  column (`sortedBy`), drop the filters (`withoutFilters`) and turn itself into a URL (`toUrl`),
  so every link on the list page keeps the other criteria.
- **Validation rules are written once.** The new order form is converted to the same `CreateOrderRequest`
  as the API and validated with its annotations; `OrderForm.fieldOf` maps each error back to the form
  field it belongs to. The browser checks the same rules (`required`, `min`, `pattern`) before sending,
  so mistakes are shown at once, but the server stays the source of truth, also for the total.
- **Readable labels in the enums.** `OrderStatus` and `PaymentOption` carry the label shown on the pages,
  so templates do not repeat text and the API keeps stable names.
- **No CDN for the front end.** Bootstrap and Bootstrap Icons are served by the application as WebJars;
  styles and scripts are public so the login page can use them.
- **DTOs at the API boundary.** Entities are never exposed. Each DTO owns its mapping
  (`toOrder()`, `from(...)`), so the mapping is written once (DRY).
- **No N+1 queries.** For a list of orders, buyers and delivery addresses are loaded with one query each.
- **Schema and data in SQL scripts.** The skeleton created the tables only after a manual
  `POST /init-data/` call. `schema.sql` and `data.sql` are run by Spring Boot on startup, so the
  application works right away. The schema was fixed along the way: `order` is a reserved word
  (renamed to `orders`), the `payment_option` and `note` columns were missing, and a plain `decimal`
  in H2 has no fraction digits (now `DECIMAL(12, 2)`).
- **One error format.** Validation errors, unknown resources and malformed requests are returned
  as `ProblemDetail` by a single `@RestControllerAdvice`.
- **Buyers with orders are kept.** Deleting a buyer that still has orders is refused with a message
  instead of failing on the foreign key.
- **KISS / YAGNI.** Spring Data JDBC as provided by the skeleton (no JPA), the existing `manager`
  naming kept, enums stored by name without custom converters, no features beyond the assignment
  in the core API.

## Tests

```bash
./mvnw test
```

| Level            | Tests                                                                 |
|------------------|-----------------------------------------------------------------------|
| Domain           | `OrderTest`, `OrderItemTest`, `OrderStatusTest`, `DisplayLabelTest` (plain JUnit) |
| DTO              | `OrderDtoMappingTest`, `CreateOrderRequestValidationTest`, `OrderSearchCriteriaTest` |
| Manager          | `OrderManagerImplTest`, `BuyerManagerImplTest` (Mockito)              |
| Repository / DB  | `OrderRepositoryTest`, `OrderSearchRepositoryTest`, `BuyerRepositoryTest` (`@DataJdbcTest`), `SeedDataTest` |
| Web layer        | `OrderRestControllerTest`, `OrderViewControllerTest` (`@WebMvcTest`), `OrderFormTest` |
| End to end       | `OrderApiIntegrationTest`, `OrderPagesIntegrationTest`, `BuyerPagesIntegrationTest`, `LoginTest`, `StaticResourcesTest` (`@SpringBootTest` + MockMvc on the seeded database) |

Every pull request is built and tested by GitHub Actions (`.github/workflows/build.yml`), which also
builds the Docker image, starts it and checks that the application answers.

## Development workflow

Work is done on short-lived branches (`feature/...`, `refactor/...`, `docs/...`, `chore/...`)
and merged into `main` through pull requests. Commit messages start with the branch name:
`feature/order-api | Add endpoint for changing order status`.

## Tech stack

Java 17, Spring Boot 3.4, Spring Data JDBC, H2, Spring Security, Thymeleaf, Bootstrap 5 (WebJars),
springdoc-openapi, Lombok, Docker (optional).
