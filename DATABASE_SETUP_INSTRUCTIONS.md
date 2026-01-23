# Dream Brew Coffee Shop - MySQL Database Setup Instructions

## Overview
This project has been fully converted to use MySQL database instead of in-memory storage. All data (users, orders, products, sales, etc.) is now stored in a MySQL database.

## Database Information

**Database Name:** `dream_brew_coffee`  
**Host:** `localhost`  
**Port:** `3306`  
**Username:** `root`  
**Password:** `` (empty by default for XAMPP)

## Setup Steps

### 1. Install XAMPP
- Download and install XAMPP from https://www.apachefriends.org/
- Make sure MySQL service is running in XAMPP Control Panel

### 2. Import Database Schema
1. Open phpMyAdmin (http://localhost/phpmyadmin)
2. Click on "Import" tab
3. Select the file: `dream_brew_coffee_complete.sql`
4. Click "Go" to import
5. The database `dream_brew_coffee` will be created automatically with all tables

### 3. Database Tables

The following tables are created:

- **users** - Customer user accounts
- **admins** - Admin accounts
- **employees** - Employee information
- **categories** - Product categories
- **products** - Coffee products
- **orders** - Order information
- **order_items** - Individual items in each order
- **cart** - Shopping cart items
- **banners** - Promotional banners
- **faqs** - Frequently asked questions
- **chat_messages** - Chatbot conversation history

### 4. Default Admin Account

After importing, you can login with:
- **Username:** `admin`
- **Password:** `admin123`

### 5. MySQL JDBC Driver

Make sure you have the MySQL JDBC driver (`mysql-connector-java-8.0.x.jar` or `mysql-connector-j-8.0.x.jar`) in your project's classpath.

If using an IDE:
- Download from: https://dev.mysql.com/downloads/connector/j/
- Add to your project's build path / libraries

### 6. Database Connection Configuration

The database connection is configured in:
`src/CoffeeShopManagementSystem/DatabaseConnection.java`

You can modify these settings if needed:
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/dream_brew_coffee";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = ""; // Change if you set a password
```

## Features Now Using MySQL

✅ **User Authentication** - Login, Signup, Password Reset  
✅ **Order Management** - Create, view, update orders  
✅ **Sales Tracking** - All sales data stored in database  
✅ **Product Management** - Products stored in database  
✅ **Cart Management** - Shopping cart persisted  
✅ **Employee Management** - Employee data in database  
✅ **Category Management** - Categories in database  
✅ **Banner Management** - Banners in database  
✅ **FAQ Management** - FAQs in database  
✅ **Chat History** - Chat messages stored in database  

## Troubleshooting

### Connection Error
If you get a connection error:
1. Make sure XAMPP MySQL is running
2. Check that database `dream_brew_coffee` exists
3. Verify username/password in `DatabaseConnection.java`
4. Ensure MySQL JDBC driver is in classpath

### Import Error
If import fails:
1. Make sure MySQL is running
2. Check file encoding (should be UTF-8)
3. Try importing table by table if needed

### Data Not Showing
1. Refresh the application
2. Check database connection
3. Verify data exists in database using phpMyAdmin

## Notes

- All data is now persistent (survives application restarts)
- Multiple users can use the system simultaneously
- Data is backed up in MySQL database
- You can export/import data using phpMyAdmin
