-- =====================================================
-- Dream Brew Coffee Shop Management System
-- Complete Database Schema
-- Database Name: dream_brew_coffee
-- =====================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS dream_brew_coffee;
USE dream_brew_coffee;

-- =====================================================
-- Table: users
-- Description: Stores customer user information
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    gender ENUM('Male', 'Female', 'Other'),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- Table: admins
-- Description: Stores admin login credentials
-- =====================================================
CREATE TABLE IF NOT EXISTS admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- Table: categories
-- Description: Stores product categories
-- =====================================================
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- Table: products
-- Description: Stores coffee products
-- =====================================================
CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category_id INT,
    image VARCHAR(255),
    available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL
);

-- =====================================================
-- Table: orders
-- Description: Stores order information
-- =====================================================
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    delivery_type ENUM('Home Delivery', 'Take Away') NOT NULL,
    address TEXT,
    status ENUM('Pending', 'Completed', 'Cancelled') DEFAULT 'Pending',
    total_price DECIMAL(10,2),
    token_number INT,
    timer_minutes INT,
    payment_method ENUM('Cash on Delivery', 'Credit Card', 'Other') DEFAULT 'Cash on Delivery',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- =====================================================
-- Table: order_items
-- Description: Stores individual items in each order
-- =====================================================
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT,
    product_id INT,
    quantity INT NOT NULL,
    customization TEXT,
    price DECIMAL(10,2),
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- =====================================================
-- Table: cart
-- Description: Stores user shopping cart items
-- =====================================================
CREATE TABLE IF NOT EXISTS cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    product_id INT,
    quantity INT DEFAULT 1,
    customization TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- =====================================================
-- Table: banners
-- Description: Stores promotional banners
-- =====================================================
CREATE TABLE IF NOT EXISTS banners (
    banner_id INT AUTO_INCREMENT PRIMARY KEY,
    image VARCHAR(255),
    title VARCHAR(100),
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- Table: faqs
-- Description: Stores frequently asked questions
-- =====================================================
CREATE TABLE IF NOT EXISTS faqs (
    faq_id INT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- Table: chat_messages
-- Description: Stores chatbot conversation history
-- =====================================================
CREATE TABLE IF NOT EXISTS chat_messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT NOT NULL,
    response TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- =====================================================
-- Insert Default Admin Account
-- =====================================================
-- Default Admin Credentials:
-- Username: admin
-- Password: admin123
-- =====================================================
INSERT INTO admins (username, email, password)
VALUES ('admin', 'admin@dreambrew.com', 'admin123')
ON DUPLICATE KEY UPDATE username=username;

-- =====================================================
-- Insert Sample Categories
-- =====================================================
INSERT INTO categories (name, description) VALUES
('Espresso', 'Strong and bold espresso-based coffees'),
('Cappuccino', 'Creamy cappuccino variations'),
('Latte', 'Smooth and milky latte options'),
('Cold Coffee', 'Refreshing cold coffee beverages'),
('Special Brews', 'Unique and special coffee creations')
ON DUPLICATE KEY UPDATE name=name;

-- =====================================================
-- Insert Sample Products
-- =====================================================
INSERT INTO products (name, description, price, category_id, image, available) VALUES
('Classic Espresso', 'Strong and bold espresso shot', 120.00, 1, 'Image/espresso.jpg', TRUE),
('Cappuccino', 'Espresso with steamed milk and foam', 150.00, 2, 'Image/Cappuccino_Coffee.jpg', TRUE),
('Caffe Latte', 'Smooth espresso with steamed milk', 160.00, 3, 'Image/latte.jpg', TRUE),
('Iced Coffee', 'Cold brewed coffee over ice', 140.00, 4, 'Image/glace coffee.jpg', TRUE),
('Mocha Coffee', 'Chocolate espresso delight', 170.00, 5, 'Image/mocha coffee.jpg', TRUE),
('Cocoa Coffee', 'Rich cocoa infused coffee', 165.00, 5, 'Image/cocoa coffee.jpg', TRUE)
ON DUPLICATE KEY UPDATE name=name;

-- =====================================================
-- Insert Sample FAQs
-- =====================================================
INSERT INTO faqs (question, answer) VALUES
('What are your operating hours?', 'We are open from 7 AM to 10 PM every day.'),
('Do you offer home delivery?', 'Yes, we offer home delivery with a 20-minute delivery time.'),
('What payment methods do you accept?', 'We currently accept Cash on Delivery. Card payment options coming soon!'),
('Can I customize my coffee?', 'Yes, you can customize beans type, milk type, sugar level, cream, toppings, and size.'),
('How long does take away take?', 'Take away orders are ready in approximately 5 minutes.')
ON DUPLICATE KEY UPDATE question=question;

-- =====================================================
-- Create Indexes for Performance
-- =====================================================
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_order_user ON orders(user_id);
CREATE INDEX idx_order_status ON orders(status);
CREATE INDEX idx_cart_user ON cart(user_id);
CREATE INDEX idx_product_category ON products(category_id);

-- =====================================================
-- Verification Queries
-- =====================================================
-- Run these queries to verify the setup:
-- SELECT * FROM admins;
-- SELECT * FROM users;
-- SELECT * FROM categories;
-- SELECT * FROM products;
-- SELECT * FROM orders;
-- SELECT * FROM faqs;
-- =====================================================


