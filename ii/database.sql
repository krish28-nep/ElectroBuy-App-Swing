CREATE DATABASE electrobuydb;

\c electrobuydb;

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    brand VARCHAR(150) NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0)
);

CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id),
    product_id INT NOT NULL REFERENCES products(id),
    price DOUBLE PRECISION NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO products (name, brand, price, stock) VALUES
('Laptop', 'Dell', 850.00, 5),
('Smartphone', 'Samsung', 620.00, 8),
('Headphones', 'Sony', 120.00, 10),
('Smartwatch', 'Apple', 399.00, 3),
('Bluetooth Speaker', 'JBL', 95.00, 6);
