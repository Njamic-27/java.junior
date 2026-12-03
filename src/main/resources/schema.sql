CREATE TABLE buyer (
    buyer_id INT auto_increment PRIMARY KEY,
    first_name varchar(100) NOT NULL,
    last_name varchar(100) NOT NULL,
    title varchar(100) NULL
);

CREATE TABLE buyer_address (
    buyer_address_id INT auto_increment PRIMARY KEY,
    city varchar(100) NOT NULL,
    street varchar(100) NOT NULL,
    home_number varchar(100) NULL
);

CREATE TABLE orders (
    order_nr INT auto_increment PRIMARY KEY,
    buyer_id INT NOT NULL,
    order_status varchar(32) NOT NULL,
    order_time TIMESTAMP NOT NULL,
    payment_option varchar(32) NOT NULL,
    delivery_address_id INT NOT NULL,
    contact_number varchar(30) NOT NULL,
    note varchar(500) NULL,
    currency varchar(3) NOT NULL,
    total_price DECIMAL(12, 2) NOT NULL,
    CONSTRAINT FK_order_to_buyer FOREIGN KEY (buyer_id) REFERENCES buyer (buyer_id),
    CONSTRAINT FK_order_to_delivery_address FOREIGN KEY (delivery_address_id) REFERENCES buyer_address (buyer_address_id)
);

CREATE TABLE order_item (
    order_item_id INT auto_increment PRIMARY KEY,
    order_nr int NOT NULL,
    item_nt smallint NOT NULL,
    name varchar(100) NOT NULL,
    quantity smallint NOT NULL,
    price decimal,
    CONSTRAINT UC_order_items UNIQUE (order_item_id, order_nr),
    CONSTRAINT FK_order_item_to_order FOREIGN KEY (order_nr) REFERENCES orders (order_nr)
);
