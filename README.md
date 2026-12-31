# Galactic Crimes On Us — E-Commerce API

**[GitHub Project Board (#26)](https://github.com/users/Hassibi501/projects/26)** | **[Companion Frontend (`galactic-crimes-client`)](https://github.com/Hassibi501/galactic-crimes-client)**

An e-commerce REST API built with **Java 17**, **Spring Boot 4**, **Spring Security (JWT)**, **Spring Data JPA**, and **MySQL 8**. It supports two Spring profiles from one codebase: `default` (`easyshop`) for full automated starter-test compatibility, and `jabba` (`galactic_crimes`) for **Galactic Crimes On Us** — an Outer Rim syndicate supply storefront with its own seeded catalog, custom startup banner, and a profile-configured 10% convenience fee.

---

## Main Features

* **Categories & Role Security (`/categories`)**
  * Public browsing (`GET /categories`, `GET /categories/{id}`, `GET /categories/{categoryId}/products`) and `ROLE_ADMIN`-restricted writes (`POST`, `PUT`, `DELETE`) returning clean `201`/`204`/`401`/`403`/`404` responses.
* **Products Bug Fixes & Unit Tests (`/products`)**
  * Fixed product search filtering so all products (featured and non-featured) return cleanly with optional `cat`, `minPrice`, `maxPrice`, and case-insensitive `subCategory` filters.
  * Fixed `PUT /products/{id}` so all editable fields — including `stock` — persist cleanly in place.
  * Verified with 13 automated JUnit 5 tests (`ProductServiceTest` Mockito unit tests + `ProductRepositoryTest` `@DataJpaTest`).
* **Persistent Shopping Cart (`/cart`)**
  * Authenticated per-user cart backed by the `cart_items` table (`GET /cart`, `POST /cart/products/{productId}`, `PUT /cart/products/{productId}`, `DELETE /cart`) using dedicated DTOs (`CartResponse`, `CartLine`, `UpdateQuantityRequest`).
* **User Profile & Request Validation (`/profile`)**
  * Authenticated `GET /profile` and `PUT /profile` strictly scoped to the JWT `Principal`.
  * **Bonus (`#9`):** `PUT /profile` validates all 8 fields via a `@Valid UpdateProfileRequest` Java `record` DTO without breaking starter `POST /register`'s initial blank `Profile` entity.
* **Transactional Checkout & Order History (`/orders`)**
  * `POST /orders` atomically validates stock across all cart items (`409 Conflict` + full rollback if any item exceeds stock), applies the active profile's fee rate (`@Value("${store.convenience-fee-rate:0.00}")` — `0%` on `default`, `10%` on `jabba`), saves `orders` + `order_line_items` (snapshotting `salesPrice`), decrements `products.stock`, and clears the cart.
  * **Bonus (`#9`):** `GET /orders` lists the logged-in user's order history; `GET /orders/{orderId}` enforces owner-scoped IDOR protection (`404` if missing, `403` if owned by another user).
* **Dual Spring Profiles (`default` & `jabba`)**
  * `application-jabba.properties`, `banner-jabba.txt`, and `database/create_database_galactic_crimes.sql` switch the API to a 3-category, 15-item catalog with zero regression on `easyshop`.
* **Companion Storefront ([`galactic-crimes-client`](https://github.com/Hassibi501/galactic-crimes-client))** *(Optional)*
  * Static HTML/CSS/JS frontend adapted from the EasyShop starter client (via steered AI-assisted updates) to fix starter bugs, wire Checkout / Orders / Stock / Profile validation, and provide a dark `jabba` theme with a `?theme=easyshop` fallback to showcase the backend end-to-end.

Full interactive endpoint docs are served at `http://localhost:8080/swagger-ui.html` (backed by [`openapi.yaml`](./src/main/resources/static/openapi.yaml)). Diagrams: [Database Schema](./docs/database.md) | [Request Flow](./docs/request-flow.md).

---

## Screenshots

### Storefront (`jabba` Profile)

| Home | Shopping Cart |
| :---: | :---: |
| <img src="./docs/images/home.png" alt="Home page catalog" width="420" /> | <img src="./docs/images/shopping_cart.png" alt="Shopping cart before checkout" width="420" /> |

| Checkout | Orders |
| :---: | :---: |
| <img src="./docs/images/shopping_cart_checkout.png" alt="Order confirmation after checkout" width="420" /> | <img src="./docs/images/store_front_orders.png" alt="Orders page" width="420" /> |

### Backend

| Insomnia Tests (`default` Profile) | Spring Boot Startup Banner (`jabba` Profile) |
| :---: | :---: |
| <img src="./docs/images/insomnia_tests.png" alt="Insomnia test run" width="420" /> | <img src="./docs/images/spring_boot_banner.png" alt="Galactic Crimes startup banner" width="420" /> |

> **Note:** The Insomnia screenshot is a zoomed-out run of the provided Capstone 3 test collection. Red results are the collection's intentional negative cases, which are expected to fail.

---

## How to Run

### Prerequisites

* **Java JDK 17+**
* **MySQL 8.x** running on `localhost:3306`
* **Maven** (or the included `./mvnw` / `mvnw.cmd` wrapper)
* *(Optional)* **VS Code Live Server** for the companion storefront

### 1. Seed MySQL Databases

Run either or both idempotent scripts in MySQL Workbench (seeded accounts in both DBs: `user`, `admin`, `george` — password `password`):

* **Default (`easyshop`):** `database/create_database_easyshop.sql`
* **Themed (`jabba`):** `database/create_database_galactic_crimes.sql`

### 2. Run in IntelliJ IDEA

1. Open `galactic-crimes-api` with a **Java 17** SDK and let Maven load `pom.xml`.
2. **`default` (`easyshop`) Run Config:** Main class `org.yearup.ECommerceApplication` with `DB_PASSWORD=<your_mysql_password>`.
3. **`jabba` (`galactic_crimes`) Run Config:** Duplicate the config and set **only** `SPRING_PROFILES_ACTIVE=jabba` and `DB_PASSWORD=<your_mysql_password>`.
   * **Note:** Do **not** set `DB_NAME` on the `jabba` config — `ECommerceApplication.main()` overrides `spring.banner.location` whenever `DB_NAME` is present.

### 3. Run from the CLI

```bash
# Default EasyShop profile (easyshop DB, 0% fee — for starter Insomnia tests)
DB_PASSWORD=<your_mysql_password> ./mvnw spring-boot:run

# Galactic Crimes profile (galactic_crimes DB, custom banner, 10% fee)
SPRING_PROFILES_ACTIVE=jabba DB_PASSWORD=<your_mysql_password> ./mvnw spring-boot:run

# Automated JUnit 5 tests (Mockito + in-memory H2, no MySQL required)
./mvnw test
```

Swagger UI is available while running at `http://localhost:8080/swagger-ui.html`.

### 4. Run Companion Storefront *(Optional)*

Clone [`galactic-crimes-client`](https://github.com/Hassibi501/galactic-crimes-client) and launch **VS Code Live Server**:
* **Galactic Crimes (`jabba`):** `http://127.0.0.1:5500/`
* **EasyShop fallback (`default`):** `http://127.0.0.1:5500/?theme=easyshop`

---

## Code Highlight

From [`OrderService.java`](./src/main/java/org/yearup/service/OrderService.java#L114-L128) — owner-scoped order lookup preventing IDOR:

```java
public OrderResponse getById(int userId, int orderId) {
    Order order = orderRepository.findById(orderId).orElse(null);

    if (order == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
    }

    if (order.getUserId() != userId) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this order");
    }

    List<OrderLineItem> orderLineItemList = orderLineItemRepository.findByOrderId(order.getOrderId());
    return OrderResponse.from(order, orderLineItemList);
}
```

`OrdersController` derives `userId` strictly from the authenticated JWT `Principal`, never from client input. Checking `order == null` (`404`) before checking `order.getUserId() != userId` (`403`) avoids a `500 NullPointerException` on missing IDs, blocks another user (e.g., `george`) from reading `user`'s order, and skips querying `order_line_items` until ownership is verified.

---

## Future Versions

Prioritized next features and the architectural changes required to build them:

1. **Single-Item Cart Removal (`DELETE /cart/products/{productId}`):** Add `deleteByUserIdAndProductId` to `CartItemRepository`, wire a transactional delete endpoint through `ShoppingCartService` and `ShoppingCartController`, and add per-item removal in `galactic-crimes-client`.
2. **Full DTO Standardization & Deduplication (`#22`):** Replace raw JPA entities at HTTP boundaries (`Categories`, `Products`, `Profile`, and `OrderLineItem` inside `OrderResponse`) with Java `record` DTOs + mappers, unify `ShoppingCart*` naming, and extract shared `Principal`-to-`userId` resolution + single-lookup `PUT` updates.
3. **Centralized RFC 7807 `ProblemDetail` Error Handling (`#11`):** Add a `@RestControllerAdvice` handler returning structured field-level error payloads for `400`/`404`/`409` while preserving Spring Security `401`/`403` handling.
4. **Multi-Currency Quotes (`#10`) & Paged Catalog / Low-Stock Alerts (`#13`):** Add a pluggable `CurrencyConverter` registry behind `GET /products/{id}/quote?currency=CR` plus separate `Pageable` (`GET /products/paged`) and admin-only `GET /products/low-stock` endpoints without changing the existing `/products` JSON array contract.
5. **Expanded Tests (`#19`, `#21`) & Storefront Polish (`FB-1`–`FB-3`):** Add Mockito/MockMvc tests for Cart, Profile, Orders, and hardened `WebSecurityConfig` defaults, plus a frontend registration modal (`POST /register`), search/sort controls, and `jabba`-isolated custom product imagery.
