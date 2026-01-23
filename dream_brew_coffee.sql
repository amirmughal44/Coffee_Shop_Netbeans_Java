-- =====================================================
-- Dream Brew Coffee Shop Management System
-- FINAL COMPLETE MySQL Database Schema for XAMPP
-- Database Name: dream_brew_coffee
-- Version: 1.1 (Updated)
-- Date: 2026
-- =====================================================
-- 
-- IMPORTANT: Import this file into phpMyAdmin to set up the database
-- All tables, relationships, indexes, and sample data are included
-- =====================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS dream_brew_coffee CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dream_brew_coffee;

-- =====================================================
-- Table: users
-- Description: Stores customer user information
-- Used for: Login, Signup, Profile Management
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    gender ENUM('Male', 'Female', 'Other'),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: admins
-- Description: Stores admin login credentials
-- Used for: Admin Login, Admin Management
-- =====================================================
CREATE TABLE IF NOT EXISTS admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: employees
-- Description: Stores employee information
-- Used for: Employee Management (Admin CRUD)
-- =====================================================
CREATE TABLE IF NOT EXISTS employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address TEXT,
    category VARCHAR(50),
    blood_group VARCHAR(10),
    joining_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_id (id),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: categories
-- Description: Stores product categories
-- Used for: Category Management (Admin CRUD)
-- =====================================================
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: products
-- Description: Stores coffee products
-- Used for: Product Management (Admin CRUD), Customer Menu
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
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
    INDEX idx_category (category_id),
    INDEX idx_available (available)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: orders
-- Description: Stores order information
-- Used for: Order Management, Sales Tracking
-- =====================================================
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    delivery_type ENUM('Home Delivery', 'Take Away') NOT NULL,
    address TEXT,
    status ENUM('Pending', 'Completed', 'Cancelled') DEFAULT 'Pending',
    total_price DECIMAL(10,2) NOT NULL,
    token_number INT,
    timer_minutes INT,
    payment_method VARCHAR(50) DEFAULT 'Cash on Delivery',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: order_items
-- Description: Stores individual items in each order
-- Used for: Order Details, Sales Reports
-- =====================================================
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    customization TEXT,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    INDEX idx_order (order_id),
    INDEX idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: cart
-- Description: Stores user shopping cart items
-- Used for: Shopping Cart Management
-- =====================================================
CREATE TABLE IF NOT EXISTS cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT DEFAULT 1,
    customization TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: banners
-- Description: Stores promotional banners
-- Used for: Banner Management (Admin CRUD)
-- =====================================================
CREATE TABLE IF NOT EXISTS banners (
    banner_id INT AUTO_INCREMENT PRIMARY KEY,
    image VARCHAR(255),
    title VARCHAR(100),
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: faqs
-- Description: Stores frequently asked questions
-- Used for: FAQ Management (Admin CRUD), Customer FAQ Display
-- =====================================================
CREATE TABLE IF NOT EXISTS faqs (
    faq_id INT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: chat_messages
-- Description: Stores chatbot conversation history
-- Used for: Customer Chatbot, Chat History
-- =====================================================
CREATE TABLE IF NOT EXISTS chat_messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT NOT NULL,
    response TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- INSERT DEFAULT DATA
-- =====================================================

-- Insert Default Admin Account
-- Default Admin Credentials:
-- Username: admin
-- Password: admin123
-- Email: admin@dreambrew.com
-- =====================================================
INSERT INTO admins (username, email, password, name, phone)
VALUES ('admin', 'admin@dreambrew.com', 'admin123', 'Administrator', '1234567890')
ON DUPLICATE KEY UPDATE username=username;

-- =====================================================
-- Insert Sample Categories
-- =====================================================
INSERT INTO categories (name, description) VALUES
('Hot Coffee', 'Strong and bold hot coffee beverages'),
('Cold Coffee', 'Refreshing cold coffee beverages'),
('Specialty', 'Unique and special coffee creations'),
('Snacks', 'Delicious snacks and pastries')
ON DUPLICATE KEY UPDATE name=name;

-- =====================================================
-- Insert Sample Products
-- =====================================================
INSERT INTO products (name, description, price, category_id, image, available) VALUES
('Espresso', 'Strong, concentrated coffee with rich flavor', 3.50, 1, 'coffee1.jpeg', TRUE),
('Cappuccino', 'Rich espresso with steamed milk foam', 4.50, 1, 'coffee2.jpeg', TRUE),
('Latte', 'Smooth espresso with steamed milk', 5.00, 1, 'coffee3.png', TRUE),
('Mocha', 'Chocolate espresso drink with whipped cream', 5.50, 1, 'coffee4.png', TRUE),
('Americano', 'Espresso with hot water, bold and smooth', 3.75, 1, 'coffee5.png', TRUE),
('Iced Coffee', 'Chilled coffee with ice cubes', 4.00, 2, 'coffee6.jpeg', TRUE),
('Cold Brew', 'Smooth cold-brewed coffee, less acidic', 4.75, 2, 'coffee7.jpeg', TRUE),
('Frappuccino', 'Blended coffee drink with ice and cream', 5.25, 2, 'coffee8.jpg', TRUE),
('Iced Latte', 'Chilled latte with ice and milk', 5.00, 2, 'coffee9.jfif', TRUE),
('Caramel Macchiato', 'Espresso with caramel and vanilla', 5.75, 3, 'coffee10.jpg', TRUE),
('Vanilla Latte', 'Smooth latte with vanilla syrup', 5.25, 3, 'coffee11.jpg', TRUE),
('Hazelnut Coffee', 'Rich coffee with hazelnut flavor', 4.75, 3, 'coffee12.jpg', TRUE)
ON DUPLICATE KEY UPDATE name=name;

-- =====================================================
-- Insert Sample FAQs
-- =====================================================
INSERT INTO faqs (question, answer) VALUES
('What are your operating hours?', 'We are open from 7 AM to 10 PM every day.'),
('Do you offer home delivery?', 'Yes, we offer home delivery with a 30-minute delivery time.'),
('What payment methods do you accept?', 'We currently accept Cash on Delivery. Card payment options coming soon!'),
('Can I customize my coffee?', 'Yes, you can customize beans type, milk type, sugar level, cream, toppings, and size.'),
('How long does take away take?', 'Take away orders are ready in approximately 15 minutes.')
ON DUPLICATE KEY UPDATE question=question;
