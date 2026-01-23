package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Order Panel - Displays all customer orders and allows cancellation.
 * Refactored to remove order creation functionality.
 */
public class OrderPanel extends JPanel {

    private JTable orderTable;
    private DefaultTableModel tableModel;
    private OrderDAO orderDAO;

    public OrderPanel() {
        this.orderDAO = new OrderDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createUI();
        refreshOrders();
    }

    private void createUI() {
        // Title
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 250));

        JLabel titleLabel = new JLabel("Customer Orders Management");
        StyleConfig.styleLargeHeading(titleLabel);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshBtn = new JButton("Refresh Orders");
        StyleConfig.stylePrimaryButton(refreshBtn);
        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.addActionListener(e -> refreshOrders());
        topPanel.add(refreshBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        String[] columns = { "ID", "Date", "Customer", "Address", "Total", "Status", "Action" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Action column
            }
        };

        orderTable = new JTable(tableModel);
        StyleConfig.styleTable(orderTable);
        orderTable.setRowHeight(50); // Increased height for buttons

        orderTable.getColumn("Action").setCellRenderer(new ActionPanelRenderer());
        orderTable.getColumn("Action").setCellEditor(new ActionPanelEditor(orderTable));
        orderTable.getColumn("Action").setPreferredWidth(220); // Wider for 2 buttons

        // Column Widths
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    public void refreshOrders() {
        List<Order> orders = orderDAO.getAllOrders();
        tableModel.setRowCount(0);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Order o : orders) {
            String dateStr = o.getCreatedAt() != null ? sdf.format(o.getCreatedAt()) : "-";
            String custName = o.getUsername() != null ? o.getUsername() : "Guest";

            tableModel.addRow(new Object[] {
                    o.getOrderId(),
                    dateStr,
                    custName,
                    o.getAddress(), // Show user address
                    "PKR " + String.format("%.2f", o.getTotalPrice()),
                    o.getStatus(),
                    "" // Empty string for Action column (rendered by custom component)
            });
        }
    }

    public void confirmOrderAt(int row) {
        int orderId = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 5);

        if ("Completed".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark Order #" + orderId + " as Completed? (Stock will be deducted)",
                "Confirm Order", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Deduct Stock First
            ProductDAO productDAO = new ProductDAO();
            List<OrderItem> items = orderDAO.getOrderItems(orderId);
            boolean stockUpdated = true;
            
            for (OrderItem item : items) {
                if (!productDAO.reduceStock(item.getProductId(), item.getQuantity())) {
                    stockUpdated = false;
                    JOptionPane.showMessageDialog(this, 
                        "Warning: Could not deduct stock for item: " + item.getProductName() + 
                        "\nPossible reason: Insufficient stock.", 
                        "Stock Error", JOptionPane.WARNING_MESSAGE);
                    // Decide whether to stop or continue. For now, we continue but warn.
                    // Strict mode would be: return;
                }
            }
            
            if (orderDAO.updateOrderStatus(orderId, "Completed")) {
                JOptionPane.showMessageDialog(this, "Order Completed!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshOrders();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update order.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void cancelOrderAt(int row) {
        int orderId = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 5);

        if ("Completed".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel Order #" + orderId + "?",
                "Cancel Order", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (orderDAO.adminCancelOrder(orderId)) { // Use adminCancel to bypass checks
                JOptionPane.showMessageDialog(this, "Order Cancelled.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshOrders();
            }
        }
    }

    // --- Custom Renderer/Editor for 3 Buttons (Confirm, Cancel, View) ---

    class ActionPanel extends JPanel {
        JButton confirmBtn = new JButton("Confirm");
        JButton cancelBtn = new JButton("Cancel");

        public ActionPanel() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);
            setBackground(Color.WHITE);

            confirmBtn.setBackground(new Color(0, 150, 0));
            confirmBtn.setForeground(Color.WHITE);
            confirmBtn.setFocusPainted(false);
            confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            confirmBtn.setPreferredSize(new Dimension(80, 30));

            cancelBtn.setBackground(new Color(200, 50, 50));
            cancelBtn.setForeground(Color.WHITE);
            cancelBtn.setFocusPainted(false);
            cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            cancelBtn.setPreferredSize(new Dimension(80, 30));

            add(confirmBtn);
            add(cancelBtn);
        }

        public void updateState(String status) {
            boolean active = !("Completed".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status));
            confirmBtn.setEnabled(active);
            cancelBtn.setEnabled(active);

            if (!active) {
                confirmBtn.setBackground(Color.LIGHT_GRAY);
                cancelBtn.setBackground(Color.LIGHT_GRAY);
            } else {
                confirmBtn.setBackground(new Color(0, 150, 0));
                cancelBtn.setBackground(new Color(200, 50, 50));
            }
        }
    }

    class ActionPanelRenderer extends DefaultCellEditor implements javax.swing.table.TableCellRenderer {
        ActionPanel panel;

        public ActionPanelRenderer() {
            super(new JCheckBox());
            panel = new ActionPanel();
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            String status = (String) table.getValueAt(row, 5);
            panel.updateState(status);
            panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return panel;
        }
    }

    class ActionPanelEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        ActionPanel panel;

        public ActionPanelEditor(JTable table) {
            panel = new ActionPanel();

            panel.confirmBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1)
                    confirmOrderAt(row);
                stopCellEditing();
            });

            panel.cancelBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1)
                    cancelOrderAt(row);
                stopCellEditing();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            String status = (String) table.getValueAt(row, 5);
            panel.updateState(status);
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }
}

// Reuse OrderDetailDialog from AdminCustomerPanel or duplicate if needed (Assuming shared package access)
// For simplicity and avoiding circular deps if separate files, we can duplicate the View Dialog or make it public in a util.
// Since we are in the same package 'CoffeeShopManagementSystem', we can use OrderDetailDialog defined in AdminCustomerPanel.java 
// BUT AdminCustomerPanel.java defines it as non-public (default). We need to make it public or duplicate.
// Strategy: I will duplicate it here as a static inner class or independent class if I can't modify the previous file easily to extract it.
// Wait, I just modified AdminCustomerPanel.java. The class OrderDetailDialog has default visibility. same package -> accessible!
// So I don't need to redefine it if I can access it. However, it's defined inside AdminCustomerPanel.java file? Use `class OrderDetailDialog` at bottom.
// Java allows multiple non-public classes in a file but only one public.
// If OrderDetailDialog is package-private in AdminCustomerPanel.java, OrderPanel.java can see it.
// I will assuming it is visible.

/**
 * Order Model Class
 * Represents an order in the system
 */
class Order {
    private int orderId;
    private int userId;
    private String deliveryType;
    private String address;
    private String status;
    private double totalPrice;
    private Integer tokenNumber;
    private Integer timerMinutes;
    private String paymentMethod;
    private Timestamp createdAt;
    private List<OrderItem> items;
    private String username; // For display purposes

    public Order() {
    }

    // Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDeliveryType() { return deliveryType; }
    public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public Integer getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(Integer tokenNumber) { this.tokenNumber = tokenNumber; }

    public Integer getTimerMinutes() { return timerMinutes; }
    public void setTimerMinutes(Integer timerMinutes) { this.timerMinutes = timerMinutes; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}

/**
 * OrderItem Model Class
 * Represents an item within an order
 */
class OrderItem {
    private int orderItemId;
    private int orderId;
    private int productId;
    private int quantity;
    private String customization;
    private double price;
    private String productName; // For display purposes
    
    public OrderItem() {}
    
    public OrderItem(int orderId, int productId, int quantity, String customization, double price) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.customization = customization;
        this.price = price;
    }
    
    // Getters and Setters
    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }
    
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public String getCustomization() { return customization; }
    public void setCustomization(String customization) { this.customization = customization; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
}

/**
 * Data Access Object for Order operations (MySQL)
 */
class OrderDAO {

    // Create a new order
    public int createOrder(Order order) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return -1;
            }

            String sql = "INSERT INTO orders (user_id, delivery_type, address, status, total_price, token_number, timer_minutes, payment_method) "
                    +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            if (order.getUserId() > 0) {
                pstmt.setInt(1, order.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, order.getDeliveryType());
            pstmt.setString(3, order.getAddress());
            pstmt.setString(4, order.getStatus() != null ? order.getStatus() : "Pending");
            pstmt.setDouble(5, order.getTotalPrice());

            if (order.getTokenNumber() != null) {
                pstmt.setInt(6, order.getTokenNumber());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }

            if (order.getTimerMinutes() != null) {
                pstmt.setInt(7, order.getTimerMinutes());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }

            pstmt.setString(8, order.getPaymentMethod() != null ? order.getPaymentMethod() : "Cash on Delivery");

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    order.setOrderId(orderId);

                    // Add order items
                    if (order.getItems() != null && !order.getItems().isEmpty()) {
                        for (OrderItem item : order.getItems()) {
                            item.setOrderId(orderId);
                            addOrderItem(item, orderId, conn);
                        }
                    }

                    return orderId;
                }
            }

            return -1;
        } catch (SQLException e) {
            System.err.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Add order item
    public boolean addOrderItem(OrderItem item) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            return addOrderItem(item, item.getOrderId(), conn);
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private boolean addOrderItem(OrderItem item, int orderId, Connection conn) {
        PreparedStatement pstmt = null;

        try {
            if (conn == null) {
                conn = DatabaseConnection.getConnection();
            }

            String sql = "INSERT INTO order_items (order_id, product_id, quantity, customization, price) " +
                    "VALUES (?, ?, ?, ?, ?)";

            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, orderId);
            pstmt.setInt(2, item.getProductId());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setString(4, item.getCustomization());
            pstmt.setDouble(5, item.getPrice());

            int result = pstmt.executeUpdate();

            if (result > 0) {
                // Get generated ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    item.setOrderItemId(rs.getInt(1));
                }

                // Set product name and Deduct Stock
                ProductDAO productDAO = new ProductDAO();
                var product = productDAO.getProductById(item.getProductId());
                if (product != null) {
                    item.setProductName(product.getName());
                    // Deduct stock immediately
                    int newQuantity = product.getQuantity() - item.getQuantity();
                    if (newQuantity < 0) newQuantity = 0; // Safety clamp, though triggers should prevent this
                    productDAO.updateProductQuantity(item.getProductId(), newQuantity);
                }

                return true;
            }

            return false;
        } catch (SQLException e) {
            System.err.println("Error adding order item: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Get order by ID
    public Order getOrderById(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }

            String sql = "SELECT o.*, u.username " +
                    "FROM orders o " +
                    "LEFT JOIN users u ON o.user_id = u.user_id " +
                    "WHERE o.order_id = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Order order = mapResultSetToOrder(rs);

                // Load order items
                List<OrderItem> items = getOrderItems(orderId);
                order.setItems(items);

                return order;
            }

            return null;
        } catch (SQLException e) {
            System.err.println("Error getting order: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Get order items
    public List<OrderItem> getOrderItems(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<OrderItem> items = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return items;
            }

            String sql = "SELECT oi.*, p.name as product_name " +
                    "FROM order_items oi " +
                    "LEFT JOIN products p ON oi.product_id = p.product_id " +
                    "WHERE oi.order_id = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setOrderItemId(rs.getInt("order_item_id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                item.setCustomization(rs.getString("customization"));
                item.setPrice(rs.getDouble("price"));
                item.setProductName(rs.getString("product_name"));
                items.add(item);
            }

            return items;
        } catch (SQLException e) {
            System.err.println("Error getting order items: " + e.getMessage());
            e.printStackTrace();
            return items;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Get all orders (for admin)
    public List<Order> getAllOrders() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return orders;
            }

            String sql = "SELECT o.*, u.username " +
                    "FROM orders o " +
                    "LEFT JOIN users u ON o.user_id = u.user_id " +
                    "ORDER BY o.created_at DESC";

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }

            return orders;
        } catch (SQLException e) {
            System.err.println("Error getting all orders: " + e.getMessage());
            e.printStackTrace();
            return orders;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Get orders by user
    public List<Order> getOrdersByUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return orders;
            }

            String sql = "SELECT o.*, u.username " +
                    "FROM orders o " +
                    "LEFT JOIN users u ON o.user_id = u.user_id " +
                    "WHERE o.user_id = ? " +
                    "ORDER BY o.created_at DESC";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }

            return orders;
        } catch (SQLException e) {
            System.err.println("Error getting orders by user: " + e.getMessage());
            e.printStackTrace();
            return orders;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Get orders by status
    public List<Order> getOrdersByStatus(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return orders;
            }

            String sql = "SELECT o.*, u.username " +
                    "FROM orders o " +
                    "LEFT JOIN users u ON o.user_id = u.user_id " +
                    "WHERE o.status = ? " +
                    "ORDER BY o.created_at DESC";

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }

            return orders;
        } catch (SQLException e) {
            System.err.println("Error getting orders by status: " + e.getMessage());
            e.printStackTrace();
            return orders;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Update order status
    public boolean updateOrderStatus(int orderId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }

            String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    public boolean adminCancelOrder(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null)
                return false;

            String sql = "UPDATE orders SET status = 'Cancelled' WHERE order_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error cancelling order by admin: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // Cancel order (only if pending and within 1 minute)
    public boolean cancelOrder(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }

            // Check if order exists and is pending
            String checkSql = "SELECT status, created_at FROM orders WHERE order_id = ?";
            pstmt = conn.prepareStatement(checkSql);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                Timestamp createdAt = rs.getTimestamp("created_at");

                if (!"Pending".equals(status)) {
                    return false;
                }

                // Check if within 1 minute
                long orderTime = createdAt.getTime();
                long currentTime = System.currentTimeMillis();
                long diffMinutes = (currentTime - orderTime) / (1000 * 60);

                if (diffMinutes <= 1) {
                    pstmt.close();
                    rs.close();

                    String updateSql = "UPDATE orders SET status = 'Cancelled' WHERE order_id = ?";
                    pstmt = conn.prepareStatement(updateSql);
                    pstmt.setInt(1, orderId);

                    return pstmt.executeUpdate() > 0;
                }
            }

            return false;
        } catch (SQLException e) {
            System.err.println("Error cancelling order: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Get statistics for dashboard
    public int getTotalOrders() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return 0;
            }

            String sql = "SELECT COUNT(*) as total FROM orders";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }

            return 0;
        } catch (SQLException e) {
            System.err.println("Error getting total orders: " + e.getMessage());
            e.printStackTrace();
            return 0;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    public int getOrdersByStatusCount(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return 0;
            }

            String sql = "SELECT COUNT(*) as total FROM orders WHERE status = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }

            return 0;
        } catch (SQLException e) {
            System.err.println("Error getting orders by status count: " + e.getMessage());
            e.printStackTrace();
            return 0;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    public double getTotalRevenue() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return 0.0;
            }

            String sql = "SELECT COALESCE(SUM(total_price), 0) as total FROM orders WHERE status IN ('Completed', 'Pending')";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

            return 0.0;
        } catch (SQLException e) {
            System.err.println("Error getting total revenue: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Helper method to map ResultSet to Order
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setDeliveryType(rs.getString("delivery_type"));
        order.setAddress(rs.getString("address"));
        order.setStatus(rs.getString("status"));
        order.setTotalPrice(rs.getDouble("total_price"));

        int tokenNumber = rs.getInt("token_number");
        if (!rs.wasNull()) {
            order.setTokenNumber(tokenNumber);
        }

        int timerMinutes = rs.getInt("timer_minutes");
        if (!rs.wasNull()) {
            order.setTimerMinutes(timerMinutes);
        }

        order.setPaymentMethod(rs.getString("payment_method"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setUsername(rs.getString("username"));

        return order;
    }

    // Helper method to close resources
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        DatabaseConnection.closeConnection(conn);
    }
}

