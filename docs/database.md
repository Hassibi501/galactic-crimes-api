# Database Schema

Both `database/create_database_easyshop.sql` (`default` profile) and `database/create_database_galactic_crimes.sql` (`jabba` profile) create this same 7-table schema.

```mermaid
erDiagram
    users ||--|| profiles : has
    users ||--o{ cart_items : has
    users ||--o{ orders : places
    categories ||--o{ products : contains
    products ||--o{ cart_items : "added to"
    products ||--o{ order_line_items : "sold as"
    orders ||--|{ order_line_items : contains

    users {
        int user_id PK
        varchar username
        varchar hashed_password
        varchar role
    }
    profiles {
        int user_id PK, FK
        varchar first_name
        varchar last_name
        varchar email
        varchar address
    }
    categories {
        int category_id PK
        varchar name
    }
    products {
        int product_id PK
        int category_id FK
        varchar name
        decimal price
        int stock
    }
    cart_items {
        int cart_item_id PK
        int user_id FK
        int product_id FK
        int quantity
    }
    orders {
        int order_id PK
        int user_id FK
        datetime date
        decimal shipping_amount
    }
    order_line_items {
        int order_line_item_id PK
        int order_id FK
        int product_id FK
        decimal sales_price
        int quantity
    }
```

`cart_items` has a unique key on `(user_id, product_id)`, so adding the same product again increases `quantity` instead of adding a new row.
