-- =====================================================
-- Dream Brew Coffee Shop Management System
-- Final Complete Database Schema
-- Compatible with: MySQL / MariaDB (XAMPP, WAMP, etc.)
-- Generated: 2026-01-19
-- =====================================================

-- 1. Database Creation
-- -----------------------------------------------------
DROP DATABASE IF EXISTS dream_brew_coffee;
CREATE DATABASE dream_brew_coffee CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dream_brew_coffee;

-- 2. Table Definitions
-- -----------------------------------------------------

-- Table: users
-- Stores customer information
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    gender ENUM('Male', 'Female', 'Other'),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_username (username),
    INDEX idx_user_email (email)
) ENGINE=InnoDB;

-- Table: admins
-- Stores administrator credentials
CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Table: employees
-- Stores staff information (Matches EmployeeDAO)
CREATE TABLE employees (
    id VARCHAR(50) PRIMARY KEY, -- Custom ID format like 'CF-John-1234'
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    address TEXT,
    category VARCHAR(50), -- Role: Barista, Server, Cook, etc.
    blood_group VARCHAR(20),
    joining_date DATE, -- Storing as DATE for better sorting
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_emp_email (email)
) ENGINE=InnoDB;

-- Table: categories
-- Product categories (Hot, Cold, Snacks, etc.)
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Table: products
-- Menu items associated with categories
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category_id INT,
    image VARCHAR(255),
    available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
    INDEX idx_prod_cat (category_id),
    INDEX idx_prod_avail (available)
) ENGINE=InnoDB;

-- Table: orders
-- Customer orders with tracking info and assigned employee
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    employee_id VARCHAR(50) DEFAULT NULL, -- Assigned employee (FK)
    delivery_type ENUM('Home Delivery', 'Take Away') NOT NULL,
    address TEXT,
    status ENUM('Pending', 'Processing', 'Preparing', 'Ready', 'Completed', 'Cancelled') DEFAULT 'Pending',
    total_price DECIMAL(10,2) NOT NULL,
    token_number INT,
    timer_minutes INT,
    payment_method VARCHAR(50) DEFAULT 'Cash on Delivery',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL,
    INDEX idx_order_user (user_id),
    INDEX idx_order_status (status),
    INDEX idx_order_emp (employee_id)
) ENGINE=InnoDB;

-- Table: order_items
-- Pivot table for Many-to-Many relation between Orders and Products
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    customization TEXT, -- JSON or text description of customization
    price DECIMAL(10,2) NOT NULL, -- Price at time of order
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Table: cart
-- Temporary storage for user selections (Matches CartDAO)
CREATE TABLE cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT DEFAULT 1,
    customization TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    UNIQUE KEY uniq_cart_item (user_id, product_id, customization(100)) -- Prevent exact duplicates
) ENGINE=InnoDB;

-- Table: feedback
-- Customer feedback/complaints (Matches FeedbackDAO)
CREATE TABLE feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT NOT NULL,
    reply TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Table: chat_messages
-- Chatbot history (Matches ChatDAO)
CREATE TABLE chat_messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT NOT NULL,
    response TEXT NOT NULL, -- Bot response
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Table: faqs
-- Frequently Asked Questions for Help section
CREATE TABLE faqs (
    faq_id INT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Table: banners
-- Marketing banners for Home screen
CREATE TABLE banners (
    banner_id INT AUTO_INCREMENT PRIMARY KEY,
    image VARCHAR(255) NOT NULL,
    title VARCHAR(100),
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- 3. Data Seeding (Sample Data)
-- -----------------------------------------------------

-- Admins
INSERT INTO admins (username, email, password, name, phone) VALUES
('admin', 'admin@dreambrew.com', 'admin123', 'System Administrator', '000-000-0000');

-- Categories
INSERT INTO categories (name, description) VALUES
('Hot Coffee', 'Rich and steaming hot espresso-based drinks'),
('Cold Coffee', 'Refreshing iced and blended coffee beverages'),
('Specialty', 'Signature blends and unique flavors'),
('Snacks', 'Fresh pastries and light bites to pair with coffee');

-- Products
INSERT INTO products (name, description, price, category_id, image, available) VALUES
-- Hot Coffee (Cat ID 1)
('Espresso', 'Pure, intense coffee flavor.', 3.50, 1, 'coffee1.jpeg', TRUE),
('Cappuccino', 'Espresso with equal parts steamed milk and foam.', 4.50, 1, 'coffee2.jpeg', TRUE),
('Latte', 'Espresso with plenty of steamed milk and a little foam.', 5.00, 1, 'coffee3.png', TRUE),
('Mocha', 'Espresso with chocolate and steamed milk.', 5.50, 1, 'coffee4.png', TRUE),
('Americano', 'Espresso diluted with hot water.', 3.75, 1, 'coffee5.png', TRUE),
-- Cold Coffee (Cat ID 2)
('Iced Coffee', 'Regular brewed coffee served chilled.', 4.00, 2, 'coffee6.jpeg', TRUE),
('Cold Brew', 'Steeped for 12 hours for a smooth flavor.', 4.75, 2, 'coffee7.jpeg', TRUE),
('Frappuccino', 'Blended ice, coffee, and whipped cream.', 5.25, 2, 'coffee8.jpg', TRUE),
('Iced Latte', 'Cold milk and espresso over ice.', 5.00, 2, 'coffee9.jfif', TRUE),
-- Specialty (Cat ID 3)
('Caramel Macchiato', 'Vanilla syrup, milk, espresso and caramel drizzle.', 5.75, 3, 'coffee10.jpg', TRUE),
('Vanilla Latte', 'Espresso, steamed milk and vanilla syrup.', 5.25, 3, 'coffee11.jpg', TRUE),
('Hazelnut Brew', 'Nutty hazelnut infused coffee.', 4.75, 3, 'coffee12.jpg', TRUE);

-- Employees
INSERT INTO employees (id, name, email, phone, address, category, blood_group, joining_date) VALUES
('CF-John-1234', 'John Barista', 'john@dream.com', '03001234567', '123 Bean St, NY', 'Barista', 'O+', '2023-01-01'),
('CF-Alice-5678', 'Alice Server', 'alice@dream.com', '03007654321', '456 Milk Ave, NY', 'Server', 'A+', '2023-02-15'),
('CF-Mike-9012', 'Mike Cook', 'mike@dream.com', '03001122334', '789 Sugar Ln, NY', 'Cook', 'B+', '2023-03-30');

-- FAQs
INSERT INTO faqs (question, answer) VALUES
('What are your operating hours?', 'We are open daily from 7:00 AM to 10:00 PM.'),
('Do you offer delivery?', 'Yes, we offer home delivery within 30 minutes for nearby locations.'),
('Can I customize my order?', 'Absolutely! You can choose milk type, additives, and toppings for any drink.'),
('What payment methods do you accept?', 'Currently we accept Cash on Delivery. Online payments are coming soon.');

-- Banners
INSERT INTO banners (image, title, description, active) VALUES
('banner1.jpg', 'Wake Up Happy', 'Start your day with our signature blend.', TRUE),
('banner2.jpg', 'Summer Special', 'Try our new Cold Brew collection.', TRUE);

-- =====================================================
-- End of Schema
-- =====================================================
