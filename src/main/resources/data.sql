INSERT INTO buyer (first_name, last_name, title) VALUES ('Jabba', 'Hutt', 'the');
INSERT INTO buyer (first_name, last_name, title) VALUES ('Anakin', 'Skywalker', NULL);
INSERT INTO buyer (first_name, last_name, title) VALUES ('Jar Jar', 'Binks', NULL);
INSERT INTO buyer (first_name, last_name, title) VALUES ('Han', 'Solo', NULL);
INSERT INTO buyer (first_name, last_name, title) VALUES ('Leia', 'Organa', 'Princess');

INSERT INTO buyer_address (city, street, home_number) VALUES ('Mos Eisley', 'Spaceport Row', '12');
INSERT INTO buyer_address (city, street, home_number) VALUES ('Coruscant', 'Senate District', '500');
INSERT INTO buyer_address (city, street, home_number) VALUES ('Alderaan', 'Palace Avenue', '1');
INSERT INTO buyer_address (city, street, home_number) VALUES ('Corellia', 'Hangar Street', '94');

INSERT INTO orders (buyer_id, order_status, order_time, payment_option, delivery_address_id, contact_number, note, currency, total_price)
VALUES (1, 'DONE', '2026-12-01 18:30:00', 'CASH', 1, '+385911111111', 'Extra spicy, please.', 'EUR', 34.50);
INSERT INTO orders (buyer_id, order_status, order_time, payment_option, delivery_address_id, contact_number, note, currency, total_price)
VALUES (2, 'PREPARING', '2026-12-02 12:15:00', 'CARD_UPFRONT', 2, '+385922222222', NULL, 'EUR', 13.10);
INSERT INTO orders (buyer_id, order_status, order_time, payment_option, delivery_address_id, contact_number, note, currency, total_price)
VALUES (5, 'WAITING_FOR_CONFIRMATION', '2026-12-02 19:45:00', 'CARD_ON_DELIVERY', 3, '+385933333333', 'Ring the bell twice.', 'EUR', 53.60);
INSERT INTO orders (buyer_id, order_status, order_time, payment_option, delivery_address_id, contact_number, note, currency, total_price)
VALUES (4, 'WAITING_FOR_CONFIRMATION', '2026-12-03 09:05:00', 'CASH', 4, '+385944444444', NULL, 'EUR', 11.50);

INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (1, 0, 'Margherita pizza', 3, 8.50);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (1, 1, 'Tiramisu', 2, 4.50);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (2, 0, 'Cevapi', 1, 9.90);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (2, 1, 'Lemonade', 1, 3.20);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (3, 0, 'Caesar salad', 2, 7.80);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (3, 1, 'Grilled salmon', 2, 16.90);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (3, 2, 'Mineral water', 2, 2.10);
INSERT INTO order_item (order_nr, item_nr, name, quantity, price) VALUES (4, 0, 'Burger', 1, 11.50);
