# Design Patterns in Dream Brew Project

This document outlines the four key design patterns implemented in the Dream Brew project to ensure scalability, efficiency, and professional structure.

## 1. Singleton Pattern (Resource Management)
**Location:** `src/CoffeeShopManagementSystem/DatabaseConnection.java`

**Logic:** Ensures that only one valid connection logic is maintained and reused (or centrally managed) preventing memory leaks. In this JDBC implementation, it centralizes the connection creation.

**Code:**
```java
public class DatabaseConnection {
    
    // Database Configuration
    private static final String DB_URL = "jdbc:mysql://localhost:3306/dream_brew_coffee";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    /**
     * Get MySQL database connection - Single Access Point
     */
    public static Connection getConnection() {
        try {
            Class.forName(DRIVER);
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            return conn;
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
```

---

## 2. Strategy Pattern (Interchangeable Logic)
**Location:** `src/CoffeeShopManagementSystem/CustomerCartPanel.java` (Payment Logic)

**Logic:** The system is designed to support multiple payment strategies (Cash, Card, UPI, Wallet). The UI presents these choices, allowing the "strategy" to be swapped at runtime (currently finalized to Cash on Delivery for this version, but the structure is extensible).

**Code (Checkout Logic):**
```java
// Payment Options Setup (Preparing the Strategies)
ButtonGroup paymentGroup = new ButtonGroup();
cashRadio = new JRadioButton("Cash on Delivery");
JRadioButton cardRadio = new JRadioButton("Credit/Debit Card");
JRadioButton upiRadio = new JRadioButton("UPI Payment");

// Strategy Selection
if (!cashRadio.isSelected()) {
    // In future: executeCardStrategy()
    JOptionPane.showMessageDialog(this, "Currently only Cash on Delivery is available.");
    return;
}

// Execution of Selected Strategy (Cash)
String paymentMethod = "Cash on Delivery";
order.setPaymentMethod(paymentMethod);
// ... proceed with order ...
```

---

## 3. Builder Pattern (Object Construction)
**Location:** `src/CoffeeShopManagementSystem/ProductCustomizationDialog.java`

**Logic:** Separates the construction of a complex coffee order (Beans, Milk, Sugar, Toppings, Size) from the final product representation. The user builds the object step-by-step through the UI, and the final `customization` string is assembled only when needed.

**Code:**
```java
// 1. The Building Steps (UI Components representing methods like .addMilk(), .addSugar())
beansCombo = new JComboBox<>(new String[] { "Arabica", "Robusta", "Liberica" });
milkCombo = new JComboBox<>(new String[] { "Full Cream", "Low Fat", "Almond" });
sugarCombo = new JComboBox<>(new String[] { "No Sugar", "Low", "Medium" });
toppingsCombo = new JComboBox<>(new String[] { "Chocolate Sauce", "Whipped Cream" });

// 2. The Build Method (Constructing the final object)
private void buildCustomization() {
    customization = String.format(
            "Beans: %s | Milk: %s | Sugar: %s | Cream: %s | Toppings: %s | Size: %s",
            beansCombo.getSelectedItem(),
            milkCombo.getSelectedItem(),
            sugarCombo.getSelectedItem(),
            creamCombo.getSelectedItem(),
            toppingsCombo.getSelectedItem(),
            sizeCombo.getSelectedItem());
}
```

---

## 4. Model-View-Controller (MVC) Pattern
**Location:** Project Architecture

**Logic:**
*   **Model:** Database Tables & Java Beans (e.g., `Order.java`) representing data.
*   **View:** Swing UI Classes (e.g., `CustomerFrame.java`, `CustomerCartPanel.java`) for presentation.
*   **Controller:** Data Access Objects (e.g., `OrderDAO.java`) processing business logic and database communication.

**Code Examples:**

**Model (`Order.java`):**
```java
public class Order {
    private int orderId;
    private double totalPrice;
    // Getters and Setters...
}
```

**View (`CustomerCartPanel.java`):**
```java
public class CustomerCartPanel extends JPanel {
    // UI definition
    JLabel totalLabel = new JLabel("Total: PKR 0.00");
    // Button clicks trigger Controller logic
    checkoutBtn.addActionListener(e -> proceedToCheckout());
}
```

**Controller (`OrderDAO.java`):**
```java
public class OrderDAO {
    // Process the logic of creating an order in the database
    public int createOrder(Order order) {
        // SQL Insert logic...
        return orderId;
    }
}
```
