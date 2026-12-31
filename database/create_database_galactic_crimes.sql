USE sys;

# ---------------------------------------------------------------------- #
# Target DBMS:           MySQL                                           #
# Project name:          Galactic Crimes On Us                           #
# ---------------------------------------------------------------------- #
DROP DATABASE IF EXISTS galactic_crimes;

CREATE DATABASE IF NOT EXISTS galactic_crimes;

USE galactic_crimes;

# ---------------------------------------------------------------------- #
# Tables (Exact 7-Table Schema Parity with easyshop)                     #
# ---------------------------------------------------------------------- #

CREATE TABLE users
(
    user_id         INT          NOT NULL AUTO_INCREMENT,
    username        VARCHAR(50)  NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    role            VARCHAR(50)  NOT NULL,
    PRIMARY KEY (user_id)
);

CREATE TABLE profiles
(
    user_id    INT          NOT NULL,
    first_name VARCHAR(50)  NOT NULL,
    last_name  VARCHAR(50)  NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    email      VARCHAR(200) NOT NULL,
    address    VARCHAR(200) NOT NULL,
    city       VARCHAR(50)  NOT NULL,
    state      VARCHAR(50)  NOT NULL,
    zip        VARCHAR(20)  NOT NULL,
    PRIMARY KEY (user_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE TABLE categories
(
    category_id INT          NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    PRIMARY KEY (category_id)
);

CREATE TABLE products
(
    product_id  INT            NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)   NOT NULL,
    price       DECIMAL(10, 2) NOT NULL,
    category_id INT            NOT NULL,
    description TEXT,
    subcategory VARCHAR(20),
    image_url   VARCHAR(200),
    stock       INT            NOT NULL DEFAULT 0,
    featured    BOOL           NOT NULL DEFAULT 0,
    PRIMARY KEY (product_id),
    FOREIGN KEY (category_id) REFERENCES categories (category_id)
);

CREATE TABLE orders
(
    order_id        INT            NOT NULL AUTO_INCREMENT,
    user_id         INT            NOT NULL,
    date            DATETIME       NOT NULL,
    address         VARCHAR(100)   NOT NULL,
    city            VARCHAR(50)    NOT NULL,
    state           VARCHAR(50)    NOT NULL,
    zip             VARCHAR(20)    NOT NULL,
    shipping_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE TABLE order_line_items
(
    order_line_item_id INT            NOT NULL AUTO_INCREMENT,
    order_id           INT            NOT NULL,
    product_id         INT            NOT NULL,
    sales_price        DECIMAL(10, 2) NOT NULL,
    quantity           INT            NOT NULL,
    discount           DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_line_item_id),
    FOREIGN KEY (order_id) REFERENCES orders (order_id),
    FOREIGN KEY (product_id) REFERENCES products (product_id)
);

CREATE TABLE cart_items
(
    cart_item_id INT NOT NULL AUTO_INCREMENT,
    user_id      INT NOT NULL,
    product_id   INT NOT NULL,
    quantity     INT NOT NULL DEFAULT 1,
    PRIMARY KEY (cart_item_id),
    UNIQUE KEY uq_cart_user_product (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id),
    FOREIGN KEY (product_id) REFERENCES products (product_id)
);


/* INSERT Users (Password for all: password) */
INSERT INTO users (username, hashed_password, role)
VALUES ('user', '$2a$10$NkufUPF3V8dEPSZeo1fzHe9ScBu.LOay9S3N32M84yuUM2OJYEJ/.', 'ROLE_USER'),
       ('admin', '$2a$10$lfQi9jSfhZZhfS6/Kyzv3u3418IgnWXWDQDk7IbcwlCFPgxg9Iud2', 'ROLE_ADMIN'),
       ('george', '$2a$10$lfQi9jSfhZZhfS6/Kyzv3u3418IgnWXWDQDk7IbcwlCFPgxg9Iud2', 'ROLE_USER');

/* INSERT Profiles */
INSERT INTO profiles (user_id, first_name, last_name, phone, email, address, city, state, zip)
VALUES (1, 'Joe', 'Joesephus', '800-555-1234', 'joejoesephus@email.com', '789 Oak Avenue', 'Dallas', 'TX', '75051'),
       (2, 'Adam', 'Admamson', '800-555-1212', 'aaadamson@email.com', '456 Elm Street', 'Dallas', 'TX', '75052'),
       (3, 'George', 'Jetson', '800-555-9876', 'george.jetson@email.com', '123 Birch Parkway', 'Dallas', 'TX', '75051');

/* INSERT Categories */
INSERT INTO categories (name, description)
VALUES ('Tactical Salvage & "Lost" Tech',
        'Pre-owned electronics, signal dampeners, and items that fell off an Imperial freighter.'),
       ('Disguises & Plausible Deniability',
        'Everyday attire engineered to help you blend into any Mos Eisley cantina or customs checkpoint.'),
       ('Safehouse & Smuggler Essentials',
        'Practical furnishings, hidden compartments, and break-room appliances for your secret outpost.');

/* INSERT Products */
-- Category 1: Tactical Salvage & "Lost" Tech
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES ('Unregistered Comlink (Burner Pack)', 49.50, 1,
        'Crystal-clear encrypted comms with a one-button "self-melt" feature for surprise inspections.',
        'smartphone.jpg', 85, 1, 'Matte Black'),
       ('Imperial Transponder "Re-Namer"', 499.00, 1,
        'Legally ambiguous hull-ID updater. Great for ships definitely purchased at a normal dealership.',
        'wireless-router.jpg', 14, 1, 'Brushed Steel'),
       ('Security-Cam Loop Module', 189.50, 1,
        'Plays 45 minutes of an empty hallway on repeat. Rated 5/5 by overnight warehouse enthusiasts.',
        'camera.jpg', 32, 0, 'Carbon'),
       ('Slicer''s Mechanical Keyboard', 129.00, 1,
        'Ultra-clicky switches so everyone in the docking bay knows you are bypassing a firewall.',
        'gaming-keyboard.jpg', 40, 0, 'Neon Green'),
       ('Slightly Warm Astromech Restraining Bolt', 24.50, 1,
        'Keeps chatty droids focused on logistics instead of reporting invoicing irregularities.',
        'external-hard-drive.jpg', 120, 0, 'Chrome');

-- Category 2: Disguises & Plausible Deniability
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES ('Generic "Definitely a Moisture Farmer" Poncho', 38.00, 2,
        'Breathable linen cloak with 11 hidden pockets for completely legal agricultural tools.',
        'mens-hoodie.jpg', 75, 1, 'Sand Tan'),
       ('Suspiciously Official Customs Clipboard', 19.50, 2,
        'Walk briskly holding this and nobody at any spaceport asks why you are in the restricted hangar.',
        'tablet.jpg', 95, 0, 'Imperial Gray'),
       ('Bounty-Hunter-Proof Sun Visor', 64.00, 2,
        'Blocks twin-sun glare and passive facial-recognition scans simultaneously.',
        'vr-headset.jpg', 50, 0, 'Obsidian'),
       ('Reversible Syndicate Trench Coat', 145.00, 2,
        'Black Syndicate formalwear on one side; cheerful Core-World tourist windbreaker on the other.',
        'mens-winter-coat.jpg', 28, 1, 'Charcoal'),
       ('Steel-Toe Cantina Loafers', 82.50, 2,
        'Slip-resistant soles for sticky floors and brisk exits out the back loading dock.',
        'mens-dress-shoes.jpg', 60, 0, 'Worn Brown');

-- Category 3: Safehouse & Smuggler Essentials
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES ('Hollowed-Out "Tax Law" Coffee Table', 210.00, 3,
        'Living-room centerpiece with a magnetically latched compartment holding 40 kg of "receipts."',
        'cutting-board-set.jpg', 18, 1, 'Walnut'),
       ('Soundproofed Briefing Room Blender', 85.00, 3,
        'Whisper-quiet smoothie maker so breakfast never interrupts sensitive cartel conference calls.',
        'blender.jpg', 35, 0, 'Silver'),
       ('Zero-Trace Industrial Paper Shredder', 115.00, 3,
        'Turns incriminating manifests into artisanal Tatooine packing confetti in 0.4 seconds.',
        'printer.jpg', 22, 0, 'Matte Black'),
       ('False-Bottom Spice Rack (Actual Spices Included)', 44.00, 3,
        'Stocked with cumin, paprika, and a completely unrelated lower tray nobody needs to open.',
        'spice-rack.jpg', 55, 0, 'Copper'),
       ('Carbonite-Grade Mini Fridge', 320.00, 3,
        'Keeps Blue Milk frost-cold for 300 years. Slight humming noise is completely normal.',
        'microwave-oven.jpg', 12, 1, 'Gunmetal');