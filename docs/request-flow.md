# Request Flow

How a request moves through the API. The active Spring profile only decides which database is used and the convenience fee rate.

```mermaid
flowchart TD
    A["Client (storefront / Insomnia)"] --> B["JWTFilter reads Bearer token"]
    B --> C["Controller"]
    C --> D{"@PreAuthorize passes?"}
    D -->|"No token"| E["401 Unauthorized"]
    D -->|"Wrong role"| F["403 Forbidden"]
    D -->|"Yes"| G["Service (business logic)"]
    G --> H["Repository (Spring Data JPA)"]
    H --> I{"Active profile"}
    I -->|"default"| J[("easyshop DB, 0% fee")]
    I -->|"jabba"| K[("galactic_crimes DB, 10% fee")]
    G --> L["JSON response"]
```

| Layer | Package | Examples |
| :--- | :--- | :--- |
| Controllers | `org.yearup.controllers` | `ProductsController`, `OrdersController` |
| Services | `org.yearup.service` | `OrderService`, `ShoppingCartService` |
| Repositories | `org.yearup.repository` | `ProductRepository`, `CartItemRepository` |
| DTOs | `org.yearup.dto` | `CartResponse`, `OrderResponse`, `UpdateProfileRequest` |
