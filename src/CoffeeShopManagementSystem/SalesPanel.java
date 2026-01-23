package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Sales Panel for viewing sales records (Admin only)
 * Updated to show granular sales data
 * 
 * @author Dream Brew Coffee Shop
 */
public class SalesPanel extends JPanel {

    private JTable salesTable;
    private DefaultTableModel salesTableModel;
    private JLabel totalAmountLabel;
    private JLabel totalOrdersCountLabel;
    private OrderDAO orderDAO;
    private JComboBox<String> filterCombo;

    public SalesPanel() {
        this.orderDAO = new OrderDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        loadSalesData();
    }

    private void createUI() {
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 250));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel titleLabel = new JLabel("Sales Records");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlPanel.setBackground(new Color(245, 245, 250));

        JLabel filterLabel = new JLabel("Filter by:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(filterLabel);
        controlPanel.add(filterLabel);
        filterCombo = new JComboBox<>(new String[] { "All Orders", "Completed", "Pending", "Cancelled" });
        filterCombo.addActionListener(e -> loadSalesData());
        controlPanel.add(filterCombo);

        JButton refreshButton = new JButton("Refresh Data");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(refreshButton);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.setForeground(new Color(101, 67, 33));
        refreshButton.addActionListener(e -> loadSalesData());
        controlPanel.add(refreshButton);

        topPanel.add(controlPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                    "Detailed Sales Information",
                    0, 0,
                    new Font("Segoe UI", Font.BOLD, 14),
                    new Color(101, 67, 33)
                )));

        // Detailed columns with item-level information
        String[] columns = { "Order ID", "Item Name", "Quantity", "Price", "User", "Date/Time", "Status", "Payment" };
        salesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        salesTable = new JTable(salesTableModel);
        CoffeeShopManagementSystem.util.StyleConfig.styleTable(salesTable);
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths for better visibility
        salesTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        salesTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        salesTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        salesTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        salesTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        salesTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        salesTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        salesTable.getColumnModel().getColumn(7).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(salesTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        summaryPanel.setBackground(Color.WHITE);

        JLabel totalLabel = new JLabel("Total Revenue (Completed Orders): ");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setForeground(new Color(101, 67, 33));
        summaryPanel.add(totalLabel);

        totalAmountLabel = new JLabel("PKR 0.00");
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalAmountLabel.setForeground(new Color(101, 67, 33));
        summaryPanel.add(totalAmountLabel);
        
        // Add total orders count
        JLabel totalOrdersLabel = new JLabel("Total Orders: ");
        totalOrdersLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalOrdersLabel.setForeground(new Color(101, 67, 33));
        summaryPanel.add(totalOrdersLabel);
        
        totalOrdersCountLabel = new JLabel("0");
        totalOrdersCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalOrdersCountLabel.setForeground(new Color(101, 67, 33));
        summaryPanel.add(totalOrdersCountLabel);

        tablePanel.add(summaryPanel, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadSalesData() {
        String filter = (String) filterCombo.getSelectedItem();
        List<Order> orders;

        if ("All Orders".equals(filter)) {
            orders = orderDAO.getAllOrders();
        } else {
            orders = orderDAO.getOrdersByStatus(filter);
        }

        salesTableModel.setRowCount(0);
        double totalRevenue = 0.0;
        int totalOrdersCount = orders.size();

        // Load detailed item-level sales data
        // Iterate backwards to show latest first
        for (int i = orders.size() - 1; i >= 0; i--) {
            Order order = orders.get(i);
            
            // Get order items for this order
            List<OrderItem> items = orderDAO.getOrderItems(order.getOrderId());
            
            // Calculate order total for revenue (only if completed)
            double orderTotal = 0.0;
            
            if (items != null && !items.isEmpty()) {
                // Add a row for each item in the order
                for (OrderItem item : items) {
                    double itemTotal = item.getPrice() * item.getQuantity();
                    orderTotal += itemTotal;
                    
                    Object[] row = {
                            "#" + order.getOrderId(),
                            item.getProductName() != null ? item.getProductName() : "Product",
                            item.getQuantity(),
                            "PKR " + String.format("%.2f", itemTotal),
                            order.getUsername() != null ? order.getUsername() : "User " + order.getUserId(),
                            order.getCreatedAt() != null ? formatDateTime(order.getCreatedAt().toString()) : "N/A",
                            order.getStatus(),
                            order.getPaymentMethod() != null ? order.getPaymentMethod() : "Cash on Delivery"
                    };
                    salesTableModel.addRow(row);
                }
            } else {
                // If no items found, show order-level data
                orderTotal = order.getTotalPrice();
                Object[] row = {
                        "#" + order.getOrderId(),
                        "N/A",
                        0,
                        "PKR " + String.format("%.2f", order.getTotalPrice()),
                        order.getUsername() != null ? order.getUsername() : "User " + order.getUserId(),
                        order.getCreatedAt() != null ? formatDateTime(order.getCreatedAt().toString()) : "N/A",
                        order.getStatus(),
                        order.getPaymentMethod() != null ? order.getPaymentMethod() : "Cash on Delivery"
                };
                salesTableModel.addRow(row);
            }
            
            // Add to revenue only if order is completed
            if ("Completed".equals(order.getStatus())) {
                totalRevenue += orderTotal > 0 ? orderTotal : order.getTotalPrice();
            }
        }

        // Update total revenue label
        totalAmountLabel.setText("PKR " + String.format("%.2f", totalRevenue));
        if (totalOrdersCountLabel != null) {
            totalOrdersCountLabel.setText(String.valueOf(totalOrdersCount));
        }
    }
    
    public void refreshSales() {
        loadSalesData();
    }
    
    private String formatDateTime(String dateTimeStr) {
        try {
            // Format: "2024-01-01 12:30:45.0" -> "2024-01-01 12:30 PM"
            if (dateTimeStr.contains(".")) {
                dateTimeStr = dateTimeStr.substring(0, dateTimeStr.indexOf("."));
            }
            return dateTimeStr;
        } catch (Exception e) {
            return dateTimeStr;
        }
    }
}
