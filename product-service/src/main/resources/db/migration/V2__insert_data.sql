-- Insert categories
INSERT INTO categories (name, description) VALUES
('Electronics', 'Gadgets, devices, and electronic accessories'),
('Books', 'Fiction, non-fiction, educational, and comic books'),
('Clothing', 'Apparel, footwear, and fashion accessories'),
('Home & Kitchen', 'Furniture, cookware, appliances, and home decor');

-- Insert products
INSERT INTO products (name, description, price, available_quantity, category_id) VALUES
('Smartphone X', 'Latest generation flagship smartphone with high-res camera', 999.99, 50, (SELECT id FROM categories WHERE name = 'Electronics')),
('Wireless Headphones', 'Noise-canceling over-ear bluetooth headphones', 199.50, 120, (SELECT id FROM categories WHERE name = 'Electronics')),
('4K Ultra HD Monitor', '27-inch IPS monitor with 144Hz refresh rate', 349.00, 30, (SELECT id FROM categories WHERE name = 'Electronics')),
('Clean Code', 'A Handbook of Agile Software Craftsmanship by Robert C. Martin', 42.99, 100, (SELECT id FROM categories WHERE name = 'Books')),
('The Pragmatic Programmer', 'Your Journey to Mastery by David Thomas and Andrew Hunt', 45.00, 85, (SELECT id FROM categories WHERE name = 'Books')),
('Cotton T-Shirt', '100% organic cotton breathable casual t-shirt', 19.99, 200, (SELECT id FROM categories WHERE name = 'Clothing')),
('Running Shoes', 'Lightweight mesh cushioning sport shoes', 89.95, 75, (SELECT id FROM categories WHERE name = 'Clothing')),
('Espresso Coffee Maker', '15-bar pressure pump espresso machine with milk frother', 149.99, 40, (SELECT id FROM categories WHERE name = 'Home & Kitchen')),
('Non-Stick Cookware Set', '10-piece aluminum cookware set with heat-resistant handles', 129.95, 25, (SELECT id FROM categories WHERE name = 'Home & Kitchen'));
