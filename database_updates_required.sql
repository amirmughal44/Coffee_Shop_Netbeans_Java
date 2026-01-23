-- =====================================================
-- DREAM BREW COFFEE - REQUIRED DATABASE UPDATES
-- Run this script in your MySQL/XAMPP Query Interface
-- =====================================================

USE dream_brew_coffee;

-- 1. Create Employees Table
-- Stores employee details for the new Employee Management System
CREATE TABLE IF NOT EXISTS employees (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(50),
    address TEXT,
    category VARCHAR(50),
    blood_group VARCHAR(20),
    joining_date VARCHAR(50)
);

-- 2. Create Feedback Table
-- Stores user feedback and admin replies
CREATE TABLE IF NOT EXISTS feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT,
    reply TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Update Orders Table - Add 'employee_id'
-- Use a safe procedure or just try running this line. 
-- If it errors saying "Duplicate column", you can ignore it.
-- ALTER TABLE orders ADD COLUMN employee_id VARCHAR(50) DEFAULT NULL;

-- 4. CRITICAL: Update Order Status Options
-- We need to add 'Processing' and 'Preparing' to the status list for the new employee workload logic.
ALTER TABLE orders MODIFY COLUMN status ENUM('Pending', 'Processing', 'Preparing', 'Completed', 'Cancelled') DEFAULT 'Pending';

-- 5. Insert Default Employees
-- This ensures you have employees to handle orders immediately.
INSERT IGNORE INTO employees (id, name, email, phone, address, category, blood_group, joining_date) VALUES 
('CF-John-1234', 'John Barista', 'john@dream.com', '1234567890', '123 Bean St', 'Barista', 'O+', '2023-01-01'),
('CF-Alice-5678', 'Alice Server', 'alice@dream.com', '0987654321', '456 Milk Ave', 'Server', 'A+', '2023-02-15'),
('CF-Mike-9012', 'Mike Cook', 'mike@dream.com', '1122334455', '789 Sugar Ln', 'Cook', 'B+', '2023-03-30');
