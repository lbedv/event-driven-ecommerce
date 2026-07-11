-- V2__insert_data.sql

INSERT INTO customer_order (id, reference, total_amount, payment_method, customer_id, created_date, last_modified_date) VALUES
(1, 'ORD-8a7b6c5d', 1250.50, 'CREDIT_CARD', 'c1-f2a8', '2024-03-15 10:30:00', '2024-03-15 10:30:00'),
(2, 'ORD-1x2y3z4w', 49.99, 'PAYPAL', 'c2-b9d3', '2024-03-16 14:15:00', '2024-03-16 14:15:00'),
(3, 'ORD-9p8o7i6u', 315.00, 'BITCOIN', 'c3-a1e5', '2024-03-17 09:45:00', '2024-03-17 09:45:00'),
(4, 'ORD-5q4w3e2r', 899.00, 'VISA', 'c1-f2a8', '2024-03-18 16:20:00', '2024-03-18 16:20:00');

INSERT INTO order_line (id, order_id, product_id, quantity) VALUES
(1, 1, 101, 1.0),
(2, 1, 105, 3.0),
(3, 2, 204, 2.0),
(4, 3, 301, 1.0),
(5, 3, 302, 1.0),
(6, 4, 101, 1.0);

-- Adjust the sequences so that subsequent inserts don't collide with our manual IDs
ALTER SEQUENCE customer_order_id_seq RESTART WITH 5;
ALTER SEQUENCE order_line_id_seq RESTART WITH 7;
