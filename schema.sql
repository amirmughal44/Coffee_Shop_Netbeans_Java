/*
 * ======================================================================================
 *                      DREAM BREW COFFEE SHOP - COMPLETE DATABASE SCHEMA
 * ======================================================================================
 * Validations are applied in the following SEQUENCE:
 * 1. Data Type Validation (Int, Varchar, Decimal)
 * 2. Nullability Validation (NOT NULL)
 * 3. Uniqueness Validation (UNIQUE keys)
 * 4. Domain Validation (CHECK constraints for positive numbers, patterns)
 * 5. Referential Integrity (FOREIGN KEY constraints)
 * 6. Business Logic Triggers (Preventing invalid state updates)
 * ======================================================================================
 */
CREATE DATABASE IF NOT EXISTS dream_brew_coffee;
USE dream_brew_coffee;

-- ======================================================================================
-- STEP 1: CLEANUP (Drop tables in reverse dependency order)
-- ======================================================================================
/*
DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS chat_messages;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS banners;
DROP TABLE IF EXISTS faqs;
DROP TABLE IF EXISTS users;
*/

-- ======================================================================================
-- STEP 2: CORE ENTITIES (Independent Tables)
-- ======================================================================================

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE CHECK (email LIKE '%_@__%.__%'),
    phone VARCHAR(20) NOT NULL CHECK (phone REGEXP '^[0-9+ -]+$'),
    address TEXT,
    role ENUM('Admin', 'Customer') NOT NULL DEFAULT 'Customer',
    gender ENUM('Male', 'Female', 'Other') DEFAULT 'Other',
    avatar VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Categories Table
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT
);

-- 3. FAQs Table
CREATE TABLE IF NOT EXISTS faqs (
    faq_id INT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Banners Table
CREATE TABLE IF NOT EXISTS banners (
    banner_id INT AUTO_INCREMENT PRIMARY KEY,
    image VARCHAR(255) NOT NULL,
    title VARCHAR(100),
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ======================================================================================
-- STEP 3: DEPENDENT ENTITIES (Tables with Foreign Keys)
-- ======================================================================================

-- 5. Products Table
CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL CHECK (price > 0),
    quantity INT NOT NULL DEFAULT 10 CHECK (quantity >= 0),
    category_id INT,
    image VARCHAR(255),
    available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL
);

-- 6. Orders Table
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    status ENUM('Pending', 'Processing', 'Completed', 'Cancelled') DEFAULT 'Pending',
    total_price DECIMAL(10, 2) NOT NULL CHECK (total_price >= 0),
    delivery_type ENUM('Dine In', 'Take Away', 'Home Delivery') NOT NULL,
    address TEXT,
    payment_method VARCHAR(50) DEFAULT 'Cash',
    token_number INT,
    timer_minutes INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 7. Order Items Table
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    customization VARCHAR(255),
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- 8. Cart Table (Shopping Cart)
CREATE TABLE IF NOT EXISTS cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    customization VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- 9. Feedback Table
CREATE TABLE IF NOT EXISTS feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    reply TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 10. Chat Messages Table (Chatbot/Support)
CREATE TABLE IF NOT EXISTS chat_messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    response TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ======================================================================================
-- STEP 4: TRIGGERS
-- ======================================================================================

DELIMITER //
CREATE TRIGGER IF NOT EXISTS check_stock_before_insert
BEFORE INSERT ON products
FOR EACH ROW
BEGIN
    IF NEW.quantity < 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Validation Error: Stock quantity cannot be negative';
    END IF;
END;//
DELIMITER ;

DELIMITER //
CREATE TRIGGER IF NOT EXISTS check_stock_before_update
BEFORE UPDATE ON products
FOR EACH ROW
BEGIN
    IF NEW.quantity < 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Validation Error: Stock quantity cannot be negative';
    END IF;
END;//
DELIMITER ;

-- ======================================================================================
-- STEP 5: SEED DATA
-- ======================================================================================

-- Categories
INSERT IGNORE INTO categories (name, description) VALUES 
('Hot Coffee', 'Steaming hot coffee varieties'),
('Cold Coffee', 'Chilled coffee for summer'),
('Specialty', 'Special blends and flavors'),
('Snacks', 'Quick bites to go with coffee');

-- Admin User: admin / admin123
INSERT IGNORE INTO users (username, password, name, email, phone, role) VALUES 
('admin', 'admin123', 'Administrator', 'admin@dreambrew.com', '1234567890', 'Admin');

-- Products (with real images and Qty 10)
INSERT IGNORE INTO products (name, description, price, quantity, category_id, image, available) VALUES
('Espresso', 'Rich and bold shot of coffee', 250.00, 10, 1, 'coffee1.jpeg', TRUE),
('Cappuccino', 'Espresso with steamed milk foam', 350.00, 10, 1, 'coffee2.jpeg', TRUE),
('Latte', 'Creamy espresso drink', 300.00, 10, 1, 'coffee3.png', TRUE),
('Americano', 'Espresso diluted with hot water', 200.00, 10, 1, 'coffee4.png', TRUE),
('Mocha', 'Chocolate infused coffee', 400.00, 10, 1, 'mocha coffee.jpg', TRUE),
('Iced Latte', 'Chilled milk and espresso', 350.00, 10, 2, 'coffee5.png', TRUE),
('Frappuccino', 'Blended ice coffee drink', 450.00, 10, 2, 'coffee6.jpeg', TRUE),
('Croissant', 'Buttery pastry', 150.00, 10, 4, 'coffee7.jpeg', TRUE),
('Chocolate Muffin', 'Rich chocolate cake', 200.00, 10, 4, 'coffee8.jpg', TRUE),
('Caramel Macchiato', 'Espresso with vanilla and caramel', 420.00, 10, 3, 'coffee10.jpg', TRUE);

-- Initial Banner
INSERT IGNORE INTO banners (image, title, description, active) VALUES
('coffeeback.jpg', 'Welcome to Dream Brew', 'Experience the best coffee in town', TRUE);
