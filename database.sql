-- =============================================
-- RESTAURANT MANAGEMENT SYSTEM DATABASE
-- Run this script on your MySQL server
-- =============================================

-- Create database
CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- Drop existing tables if they exist (for clean setup)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS table_assignments;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS restaurant_tables;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- Create Users table
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100)
);

-- Create Restaurant Tables table
CREATE TABLE restaurant_tables (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_number INT NOT NULL UNIQUE,
    capacity INT NOT NULL,
    status VARCHAR(20) DEFAULT 'AVAILABLE'
);

-- Create Products table
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    description TEXT,
    available BOOLEAN DEFAULT TRUE
);

-- Create Orders table
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_id BIGINT,
    waiter_id BIGINT,
    order_time DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    total_amount DECIMAL(10,2),
    customer_name VARCHAR(100),
    special_instructions TEXT,
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id) ON DELETE SET NULL,
    FOREIGN KEY (waiter_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create Order Items table
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    special_instructions TEXT,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Create Table Assignments table
CREATE TABLE table_assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    waiter_id BIGINT NOT NULL,
    table_id BIGINT NOT NULL UNIQUE,
    FOREIGN KEY (waiter_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id) ON DELETE CASCADE
);

-- =============================================
-- INSERT SAMPLE DATA
-- =============================================

-- Users (password: admin for admin, waiter for waiters - plain text for demo)
INSERT INTO users (username, password, role, full_name, email) VALUES 
('admin', 'admin', 'ADMIN', 'System Administrator', 'admin@restaurant.com'),
('waiter', 'waiter', 'WAITER', 'Demo Waiter', 'waiter@restaurant.com'),
('john_waiter', 'waiter', 'WAITER', 'John Smith', 'john@restaurant.com');

-- Tables
INSERT INTO restaurant_tables (table_number, capacity, status) VALUES 
(1, 2, 'AVAILABLE'), (2, 2, 'AVAILABLE'), (3, 4, 'AVAILABLE'), (4, 4, 'AVAILABLE'), (5, 6, 'AVAILABLE');

-- Products
INSERT INTO products (name, category, price, description, available) VALUES
('Garlic Bread', 'APPETIZER', 4.99, 'Toasted bread with garlic butter', TRUE),
('Margherita Pizza', 'MAIN_COURSE', 12.99, 'Fresh mozzarella and basil', TRUE),
('Coca Cola', 'BEVERAGE', 2.49, 'Refreshing soft drink', TRUE),
('Chocolate Cake', 'DESSERT', 6.99, 'Rich chocolate layer cake', TRUE);

-- Sample Order
INSERT INTO orders (table_id, waiter_id, order_time, status, total_amount, customer_name) 
VALUES (1, 2, NOW(), 'PENDING', 0, 'Test Customer');

-- Sample Order Item
SET @order_id = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity) 
VALUES (@order_id, 2, 1);
UPDATE orders SET total_amount = (SELECT SUM(quantity * price) FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE order_id = @order_id) WHERE id = @order_id;

-- Sample Table Assignment
INSERT INTO table_assignments (waiter_id, table_id) VALUES (2, 1), (2, 2);

-- Show created tables
SHOW TABLES;
SELECT 'Database setup complete!' AS Status;
SELECT * FROM users;