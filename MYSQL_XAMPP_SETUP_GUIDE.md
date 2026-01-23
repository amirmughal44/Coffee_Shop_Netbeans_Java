# 🗄️ MySQL XAMPP Database Setup Guide
## Dream Brew Coffee Shop Management System

This guide will walk you through setting up the MySQL database using XAMPP for the Dream Brew Coffee Shop Management System.

---

## 📋 Prerequisites

1. **XAMPP** installed on your system
   - Download from: https://www.apachefriends.org/
   - Install XAMPP (includes MySQL, Apache, PHP, phpMyAdmin)

2. **MySQL Connector/J** (JDBC Driver)
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Version: 8.0.x or higher
   - File: `mysql-connector-java-8.0.xx.jar`

---

## 🚀 Step-by-Step Database Setup

### Step 1: Start XAMPP Services

1. **Open XAMPP Control Panel**
   - Windows: Search for "XAMPP Control Panel" in Start Menu
   - The control panel shows all available services

2. **Start MySQL Service**
   - Click the **"Start"** button next to MySQL
   - Wait until the status shows **"Running"** (green)
   - Note: Apache is not required for this Java application

3. **Verify MySQL is Running**
   - Status should show: `MySQL [Running]`
   - Port: `3306` (default MySQL port)

---

### Step 2: Access phpMyAdmin

1. **Open phpMyAdmin**
   - Click **"Admin"** button next to MySQL in XAMPP Control Panel
   - OR open browser and go to: `http://localhost/phpmyadmin`

2. **Login to phpMyAdmin**
   - Username: `root`
   - Password: (leave empty by default, or enter your MySQL root password if you set one)
   - Click **"Go"** or press Enter

---

### Step 3: Create the Database

#### Method 1: Using SQL Script (Recommended)

1. **Open SQL Tab in phpMyAdmin**
   - Click on **"SQL"** tab at the top

2. **Copy and Paste the Complete Schema**
   - Open the file: `dream_brew_coffee_schema.sql`
   - Copy ALL the contents
   - Paste into the SQL text area in phpMyAdmin

3. **Execute the Script**
   - Click **"Go"** button
   - You should see success messages for each table creation

4. **Verify Database Creation**
   - Check left sidebar - you should see `dream_brew_coffee` database
   - Click on it to see all tables

#### Method 2: Manual Creation

1. **Create Database**
   - Click **"New"** in the left sidebar
   - Database name: `dream_brew_coffee`
   - Collation: `utf8mb4_general_ci`
   - Click **"Create"**

2. **Import SQL File**
   - Select `dream_brew_coffee` database
   - Click **"Import"** tab
   - Click **"Choose File"**
   - Select `dream_brew_coffee_schema.sql`
   - Click **"Go"**

---

### Step 4: Verify Database Structure

After creating the database, verify all tables are created:

1. **Click on `dream_brew_coffee` database** in the left sidebar

2. **You should see these tables:**
   - ✅ `users` - Customer user accounts
   - ✅ `admins` - Admin accounts
   - ✅ `categories` - Product categories
   - ✅ `products` - Coffee products
   - ✅ `orders` - Order information
   - ✅ `order_items` - Items in each order
   - ✅ `cart` - Shopping cart items
   - ✅ `banners` - Promotional banners
   - ✅ `faqs` - Frequently asked questions
   - ✅ `chat_messages` - Chatbot conversation history

3. **Check Sample Data**
   - Click on `admins` table → Browse → Should see default admin account
   - Click on `categories` table → Browse → Should see 5 categories
   - Click on `products` table → Browse → Should see sample coffee products
   - Click on `faqs` table → Browse → Should see sample FAQs

---

### Step 5: Configure Database Connection in Java

1. **Open the Project in NetBeans**

2. **Edit DatabaseConnection.java**
   - File: `src/CoffeeShopManagementSystem/DatabaseConnection.java`

3. **Update Connection Details:**
   ```java
   private static final String DB_URL = "jdbc:mysql://localhost:3306/dream_brew_coffee";
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = ""; // Leave empty if no password set
   ```

4. **If you set a MySQL root password:**
   ```java
   private static final String DB_PASSWORD = "your_password_here";
   ```

---

### Step 6: Add MySQL Connector to Project

#### In NetBeans:

1. **Right-click on project** → **Properties**

2. **Libraries** → **Compile** tab

3. **Click "Add JAR/Folder"**

4. **Browse to your MySQL Connector location:**
   - Usually: `C:\xampp\mysql\lib\mysql-connector-java-8.0.xx.jar`
   - OR download from MySQL website

5. **Select the JAR file** → **Open**

6. **Click "OK"**

---

## 📊 Database Tables Explained

### 1. **users** - Customer Accounts
- Stores customer registration information
- Fields: user_id, username, email, password, gender, phone, avatar

### 2. **admins** - Admin Accounts
- Stores admin login credentials
- Default admin: username=`admin`, password=`admin123`

### 3. **categories** - Product Categories
- Coffee categories (Espresso, Cappuccino, Latte, etc.)
- Fields: category_id, name, description

### 4. **products** - Coffee Products
- All coffee items with prices and images
- Fields: product_id, name, description, price, category_id, image, available

### 5. **orders** - Order Information
- Main order records
- Fields: order_id, user_id, delivery_type, address, status, total_price, token_number, timer_minutes

### 6. **order_items** - Order Items
- Individual items in each order with customizations
- Fields: order_item_id, order_id, product_id, quantity, customization, price

### 7. **cart** - Shopping Cart
- Temporary cart items per user
- Fields: cart_id, user_id, product_id, quantity, customization

### 8. **banners** - Promotional Banners
- Home page promotional banners
- Fields: banner_id, image, title, description, active

### 9. **faqs** - Frequently Asked Questions
- FAQ questions and answers
- Fields: faq_id, question, answer

### 10. **chat_messages** - Chatbot History
- Customer support chat history
- Fields: message_id, user_id, message, response, created_at

---

## 🔧 Common Issues & Solutions

### Issue 1: "Access Denied for user 'root'@'localhost'"

**Solution:**
- Check if MySQL password is set
- Update `DB_PASSWORD` in `DatabaseConnection.java`
- OR reset MySQL root password in XAMPP

### Issue 2: "Unknown database 'dream_brew_coffee'"

**Solution:**
- Database not created yet
- Follow Step 3 to create the database
- Verify database name matches exactly: `dream_brew_coffee`

### Issue 3: "Communications link failure"

**Solution:**
- MySQL service not running in XAMPP
- Start MySQL service in XAMPP Control Panel
- Check if port 3306 is available

### Issue 4: "ClassNotFoundException: com.mysql.cj.jdbc.Driver"

**Solution:**
- MySQL Connector JAR not added to project
- Follow Step 6 to add the connector
- Verify JAR file is in project libraries

### Issue 5: "Table doesn't exist"

**Solution:**
- Tables not created
- Run the SQL script again
- Check if you selected the correct database

---

## ✅ Verification Checklist

Before running the application, verify:

- [ ] XAMPP MySQL service is running
- [ ] Database `dream_brew_coffee` exists
- [ ] All 10 tables are created
- [ ] Default admin account exists (username: admin, password: admin123)
- [ ] Sample categories exist (5 categories)
- [ ] Sample products exist (6 products)
- [ ] Sample FAQs exist (5 FAQs)
- [ ] MySQL Connector JAR is added to project
- [ ] DatabaseConnection.java has correct credentials
- [ ] Test connection works (run Main.java)

---

## 🧪 Test Database Connection

1. **Run the Application**
   - Open `Main.java` in NetBeans
   - Right-click → **Run File**
   - Check console for connection messages

2. **Expected Output:**
   - If connection successful: Login window opens
   - If connection fails: Error message in console

3. **Test Login:**
   - Admin Login:
     - Username: `admin`
     - Password: `admin123`
   - Customer: Create new account via Sign Up

---

## 📝 Default Credentials

### Admin Account
- **Username:** `admin`
- **Password:** `admin123`
- **Email:** `admin@dreambrew.com`

### Customer Account
- Create new account via Sign Up button
- No default customer accounts

---

## 🔄 Resetting the Database

If you need to reset the database:

1. **Drop Database:**
   ```sql
   DROP DATABASE IF EXISTS dream_brew_coffee;
   ```

2. **Recreate:**
   - Follow Step 3 again
   - Run the complete SQL script

---

## 📞 Additional Help

### MySQL Command Line (Alternative to phpMyAdmin)

1. **Open Command Prompt/Terminal**

2. **Navigate to MySQL bin:**
   ```bash
   cd C:\xampp\mysql\bin
   ```

3. **Login to MySQL:**
   ```bash
   mysql -u root -p
   ```
   (Press Enter if no password, or enter password)

4. **Create Database:**
   ```sql
   CREATE DATABASE dream_brew_coffee;
   USE dream_brew_coffee;
   ```

5. **Run SQL Script:**
   ```bash
   source C:\path\to\dream_brew_coffee_schema.sql
   ```

---

## 🎯 Quick Start Summary

1. ✅ Start XAMPP MySQL service
2. ✅ Open phpMyAdmin (http://localhost/phpmyadmin)
3. ✅ Create database: `dream_brew_coffee`
4. ✅ Import/Execute: `dream_brew_coffee_schema.sql`
5. ✅ Verify tables and sample data
6. ✅ Add MySQL Connector JAR to NetBeans project
7. ✅ Update DatabaseConnection.java with correct password
8. ✅ Run Main.java and test login

---

**🎉 Your database is now ready! You can start using the Dream Brew Coffee Shop Management System.**

---

*Last Updated: 2024*
*Database: MySQL (XAMPP)*
*Version: 1.0*

