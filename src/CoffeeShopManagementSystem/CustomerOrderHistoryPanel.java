package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer Order History Panel - View and manage orders
 */
public class CustomerOrderHistoryPanel extends JPanel {

    private User currentUser;
    private OrderDAO orderDAO;
    private JTabbedPane tabbedPane;
    private JTable completedTable;
    private JTable cancelledTable;
    private DefaultTableModel completedModel;
    private DefaultTableModel cancelledModel;

    public CustomerOrderHistoryPanel(User user) {
        this.currentUser = user;
        this.orderDAO = new OrderDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        refreshOrders();
    }

    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("My Orders");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Tabbed pane for order lists
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // 1. Orders Tab (Includes all valid orders)
        String[] ordersColumns = { "Order ID", "Items", "Total", "Delivery Type", "Status", "Timer/Token", "Actions" };
        completedModel = new DefaultTableModel(ordersColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Actions column
            }
        };
        completedTable = createOrderTable(completedModel);
        JScrollPane ordersScroll = new JScrollPane(completedTable);
        ordersScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                "Orders",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(101, 67, 33)));
        tabbedPane.addTab("Orders", ordersScroll);

        // 2. Cancelled Orders Tab
        String[] cancelledColumns = { "Order ID", "Items", "Total", "Delivery Type", "Status", "Timer/Token",
                "Actions" };
        cancelledModel = new DefaultTableModel(cancelledColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Actions column
            }
        };
        cancelledTable = createOrderTable(cancelledModel);
        JScrollPane cancelledScroll = new JScrollPane(cancelledTable);
        cancelledScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                "Cancelled Orders",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(101, 67, 33)));
        tabbedPane.addTab("Cancelled Orders", cancelledScroll);

        add(tabbedPane, BorderLayout.CENTER);
    }

    // Helper method
    private JTable createOrderTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(50);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(new Color(250, 248, 245));
        table.setForeground(new Color(101, 67, 33));
        table.getTableHeader().setBackground(new Color(245, 235, 220));
        table.getTableHeader().setForeground(new Color(101, 67, 33));
        table.setGridColor(new Color(200, 190, 180));

        // Custom renderer for actions column
        table.getColumn("Actions").setCellRenderer(new OrderButtonRenderer());
        table.getColumn("Actions").setCellEditor(new OrderButtonEditor(new JCheckBox(), this));

        return table;
    }

    public void refreshOrders() {
        List<Order> allOrders = orderDAO.getOrdersByUser(currentUser.getUserId());

        // Clear existing data
        completedModel.setRowCount(0);
        cancelledModel.setRowCount(0);

        // Populate tables
        for (Order order : allOrders) {
            List<OrderItem> items = orderDAO.getOrderItems(order.getOrderId());
            String itemsSummary = buildItemsSummary(items);

            String timerToken = "";
            if (order.getTokenNumber() != null) {
                timerToken = "Token: #" + order.getTokenNumber();
            } else if (order.getTimerMinutes() != null) {
                timerToken = order.getTimerMinutes() + " min";
            }

            Object[] rowData = {
                    order.getOrderId(),
                    itemsSummary,
                    "PKR " + String.format("%.2f", order.getTotalPrice()),
                    order.getDeliveryType(),
                    order.getStatus(),
                    timerToken,
                    "View Details"
            };

            if ("Cancelled".equals(order.getStatus())) {
                cancelledModel.addRow(rowData);
            } else {
                completedModel.addRow(rowData);
            }
        }
    }

    private String buildItemsSummary(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return "No items";
        }

        StringBuilder summary = new StringBuilder();
        int count = 0;
        for (OrderItem item : items) {
            if (count > 0)
                summary.append(", ");
            summary.append(item.getProductName() != null ? item.getProductName() : "Item")
                    .append(" x").append(item.getQuantity());
            count++;
            if (count >= 3) {
                summary.append("...");
                break;
            }
        }
        return summary.toString();
    }

    public void viewOrderDetails(int orderId) {
        Order order = orderDAO.getOrderById(orderId);
        if (order != null) {
            OrderDetailsDialog dialog = new OrderDetailsDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    order);
            dialog.setVisible(true);
            refreshOrders();
        }
    }

    // Removed cancelOrder method as per request to move orders directly to
    // completed
}

/**
 * Order Button Renderer
 */
class OrderButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public OrderButtonRenderer() {
        setOpaque(true);
    }

    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        setText("View Details");
        setBackground(new Color(101, 67, 33));
        setForeground(Color.WHITE);
        return this;
    }
}

/**
 * Order Button Editor
 */
class OrderButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private String label;
    private boolean isPushed;
    private int row;
    private CustomerOrderHistoryPanel parentPanel;
    private JTable table;

    public OrderButtonEditor(JCheckBox checkBox, CustomerOrderHistoryPanel panel) {
        super(checkBox);
        this.parentPanel = panel;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }

    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        this.table = table;
        this.row = row;
        label = "View Details";
        button.setText(label);
        button.setBackground(new Color(101, 67, 33));
        button.setForeground(Color.WHITE);
        isPushed = true;
        return button;
    }

    public Object getCellEditorValue() {
        if (isPushed && table != null && row >= 0 && row < table.getRowCount()) {
            try {
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                int orderId = (Integer) model.getValueAt(row, 0);
                parentPanel.viewOrderDetails(orderId);
            } catch (Exception e) {
                // Ignore
            }
        }
        isPushed = false;
        return label;
    }

    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}

/**
 * Order Details Dialog
 */
class OrderDetailsDialog extends JDialog {
    private Order order;
    private OrderDAO orderDAO;

    public OrderDetailsDialog(JFrame parent, Order order) {
        super(parent, "Order Details #" + order.getOrderId(), true);
        this.order = order;
        this.orderDAO = new OrderDAO();

        // Reload order
        Order freshOrder = orderDAO.getOrderById(order.getOrderId());
        if (freshOrder != null) {
            this.order = freshOrder;
        }

        setSize(400, 600); // Increased height and decreased width for better mobile-like view if needed,
                           // or keep standard
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        createUI();
    }

    private void createUI() {
        // Use a ScrollPane for the entire dialog content to ensure everything is
        // visible on small screens
        JPanel wrapperPanel = new JPanel(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(250, 248, 245));

        // Order info
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(new Color(250, 248, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Ensure labels fill space

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel orderIdLabel = new JLabel("Order ID:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(orderIdLabel);
        infoPanel.add(orderIdLabel, gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel("#" + order.getOrderId()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel statusLabel2 = new JLabel("Status:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(statusLabel2);
        infoPanel.add(statusLabel2, gbc);
        gbc.gridx = 1;
        JLabel statusLabel = new JLabel(order.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        if ("Pending".equals(order.getStatus())) {
            statusLabel.setForeground(new Color(255, 165, 0));
        } else if ("Completed".equals(order.getStatus())) {
            statusLabel.setForeground(new Color(0, 150, 0));
        } else {
            statusLabel.setForeground(Color.RED);
        }
        infoPanel.add(statusLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel deliveryTypeLabel = new JLabel("Delivery Type:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(deliveryTypeLabel);
        infoPanel.add(deliveryTypeLabel, gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(order.getDeliveryType() != null ? order.getDeliveryType() : "N/A"), gbc);

        if (order.getAddress() != null && !order.getAddress().isEmpty()) {
            gbc.gridx = 0;
            gbc.gridy = 3;
            JLabel addressLabel2 = new JLabel("Address:");
            CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(addressLabel2);
            infoPanel.add(addressLabel2, gbc);
            gbc.gridx = 1;
            infoPanel.add(new JLabel("<html><p style='width:200px'>" + order.getAddress() + "</p></html>"), gbc);
        }

        int gridY = 4;

        if (order.getTokenNumber() != null) {
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel tokenNumberLabel = new JLabel("Token Number:");
            CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(tokenNumberLabel);
            infoPanel.add(tokenNumberLabel, gbc);
            gbc.gridx = 1;
            JLabel tokenLabel = new JLabel("#" + order.getTokenNumber());
            tokenLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            tokenLabel.setForeground(new Color(101, 67, 33));
            infoPanel.add(tokenLabel, gbc);
        }

        if (order.getTimerMinutes() != null) {
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel estimatedTimeLabel = new JLabel("Estimated Time:");
            CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(estimatedTimeLabel);
            infoPanel.add(estimatedTimeLabel, gbc);
            gbc.gridx = 1;
            infoPanel.add(new JLabel(order.getTimerMinutes() + " minutes"), gbc);
        }

        gbc.gridx = 0;
        gbc.gridy = gridY++;
        JLabel paymentMethodLabel = new JLabel("Payment Method:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(paymentMethodLabel);
        infoPanel.add(paymentMethodLabel, gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(order.getPaymentMethod() != null ? order.getPaymentMethod() : "Cash on Delivery"),
                gbc);

        gbc.gridx = 0;
        gbc.gridy = gridY++;
        JLabel totalAmountLabel2 = new JLabel("Total Amount:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(totalAmountLabel2);
        infoPanel.add(totalAmountLabel2, gbc);
        gbc.gridx = 1;
        JLabel totalLabel = new JLabel("PKR " + String.format("%.2f", order.getTotalPrice()));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(new Color(0, 150, 0));
        infoPanel.add(totalLabel, gbc);

        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // Order items
        List<OrderItem> items = orderDAO.getOrderItems(order.getOrderId());
        String[] columns = { "Product", "Qty", "Price", "Total" }; // Simplified columns for cleaner view
        DefaultTableModel itemsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (items != null && !items.isEmpty()) {
            for (OrderItem item : items) {
                double itemTotal = item.getPrice() * item.getQuantity();
                String name = item.getProductName() != null ? item.getProductName() : "Product";
                itemsModel.addRow(new Object[] {
                        name,
                        item.getQuantity(),
                        "PKR " + String.format("%.0f", item.getPrice()),
                        "PKR " + String.format("%.0f", itemTotal)
                });
            }
        } else {
            itemsModel.addRow(new Object[] { "No items", "", "", "" });
        }

        JTable itemsTable = new JTable(itemsModel);
        itemsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemsTable.setRowHeight(30);
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(150); // Product column wider
        itemsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        itemsTable.setBackground(new Color(250, 248, 245));

        JScrollPane itemsScroll = new JScrollPane(itemsTable);
        itemsScroll.setPreferredSize(new Dimension(350, 150)); // Explicit size preference
        itemsScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                "Order Items",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(101, 67, 33)));

        mainPanel.add(itemsScroll, BorderLayout.CENTER);

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(250, 248, 245));
        JButton closeBtn = new JButton("Close");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(closeBtn);
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        wrapperPanel.add(mainPanel);
        JScrollPane mainScroll = new JScrollPane(wrapperPanel);
        mainScroll.setBorder(null);
        add(mainScroll);
    }
}
