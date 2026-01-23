package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Customer Management Panel
 * Fixed Button Functionality and UI
 */
public class AdminCustomerPanel extends JPanel {

    private UserDAO userDAO;
    private OrderDAO orderDAO;
    private JTable customerTable;
    private DefaultTableModel tableModel;

    public AdminCustomerPanel() {
        this.userDAO = new UserDAO();
        this.orderDAO = new OrderDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        loadCustomers();
    }

    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("Customer Management");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Table
        String[] columns = { "ID", "Username", "Email", "Phone", "Gender", "Total Orders", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Enable editing for Actions column
            }
        };
        customerTable = new JTable(tableModel);
        CoffeeShopManagementSystem.util.StyleConfig.styleTable(customerTable);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom renderer for actions
        customerTable.getColumn("Actions").setCellRenderer(new CustomerButtonRenderer());
        customerTable.getColumn("Actions").setCellEditor(new CustomerButtonEditor(new JCheckBox(), this));

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Customers"));
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(245, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton refreshBtn = new JButton("Refresh");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(refreshBtn);
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshBtn.setForeground(new Color(101, 67, 33));
        refreshBtn.addActionListener(e -> loadCustomers());

        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadCustomers() {
        List<User> users = userDAO.getAllUsers();
        tableModel.setRowCount(0);

        for (User user : users) {
            List<Order> orders = orderDAO.getOrdersByUser(user.getUserId());
            int totalOrders = orders.size();

            Object[] row = {
                    user.getUserId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getPhone() != null ? user.getPhone() : "",
                    user.getGender() != null ? user.getGender() : "",
                    totalOrders,
                    "Actions"
            };
            tableModel.addRow(row);
        }
    }

    public void viewCustomerOrders(int userId) {
        User user = userDAO.getUserById(userId);
        if (user != null) {
            CustomerOrdersDialog dialog = new CustomerOrdersDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    user);
            dialog.setVisible(true);
        }
    }
    
    public void deleteCustomer(int userId) {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Customer not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Check if customer has orders
        List<Order> orders = orderDAO.getOrdersByUser(userId);
        if (!orders.isEmpty()) {
            int option = JOptionPane.showConfirmDialog(
                this,
                "This customer has " + orders.size() + " order(s).\n" +
                "Deleting will remove all associated data.\n\n" +
                "Are you sure you want to delete this customer?",
                "Confirm Delete Customer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (option != JOptionPane.YES_OPTION) {
                return;
            }
        } else {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete customer: " + user.getUsername() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        if (userDAO.deleteUser(userId)) {
            JOptionPane.showMessageDialog(this, 
                "Customer deleted successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            loadCustomers();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to delete customer.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}

/**
 * Customer Orders Dialog
 */
class CustomerOrdersDialog extends JDialog {
    private User user;
    private OrderDAO orderDAO;

    public CustomerOrdersDialog(JFrame parent, User user) {
        super(parent, "Order History - " + user.getUsername(), true);
        this.user = user;
        this.orderDAO = new OrderDAO();

        setSize(900, 600); // Increased size
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        createUI();
    }

    private void createUI() {
        // Customer info
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Customer Information"));
        infoPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel usernameLabel = new JLabel("Username:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(usernameLabel);
        infoPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(user.getUsername()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel emailLabel = new JLabel("Email:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(emailLabel);
        infoPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(user.getEmail()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel phoneLabel = new JLabel("Phone:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(phoneLabel);
        infoPanel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(user.getPhone() != null ? user.getPhone() : "N/A"), gbc);

        add(infoPanel, BorderLayout.NORTH);

        // Orders table
        String[] columns = { "Order ID", "Date", "Status", "Actions" };
        DefaultTableModel ordersModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };

        List<Order> orders = orderDAO.getOrdersByUser(user.getUserId());

        if (orders == null || orders.isEmpty()) {
            JPanel noOrdersPanel = new JPanel(new BorderLayout());
            noOrdersPanel.setBackground(Color.WHITE);
            JLabel noOrdersLabel = new JLabel("No orders found for this customer.");
            noOrdersLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            noOrdersLabel.setHorizontalAlignment(SwingConstants.CENTER);
            noOrdersLabel.setForeground(new Color(100, 100, 100));
            noOrdersPanel.add(noOrdersLabel, BorderLayout.CENTER);
            add(noOrdersPanel, BorderLayout.CENTER);
        } else {
            // Populate orders table (latest first)
            for (int i = orders.size() - 1; i >= 0; i--) {
                Order order = orders.get(i);
                
                String dateStr = "N/A";
                if (order.getCreatedAt() != null) {
                    try {
                        dateStr = order.getCreatedAt().toString().substring(0, 16);
                    } catch (Exception e) {
                        dateStr = order.getCreatedAt().toString();
                    }
                }

                ordersModel.addRow(new Object[] {
                        "#" + order.getOrderId(),
                        dateStr,
                        order.getStatus() != null ? order.getStatus() : "N/A",
                        "View Details"
                });
            }

            JTable ordersTable = new JTable(ordersModel);
            StyleConfig.styleTable(ordersTable);
            
            // Custom Button Renderer for View
            ordersTable.getColumn("Actions").setCellRenderer(new ViewButtonRenderer());
            ordersTable.getColumn("Actions").setCellEditor(new ViewButtonEditor(new JCheckBox(), user));

            JScrollPane scrollPane = new JScrollPane(ordersTable);
            scrollPane.setBorder(BorderFactory.createTitledBorder("Order History (" + orders.size() + " orders)"));
            add(scrollPane, BorderLayout.CENTER);
        }

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton closeBtn = new JButton("Close");
        StyleConfig.stylePrimaryButton(closeBtn);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setForeground(new Color(101, 67, 33));
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    // View Button Renderer
    class ViewButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ViewButtonRenderer() {
            setOpaque(true);
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText("View Details");
            setBackground(new Color(0, 100, 0));
            setForeground(Color.WHITE);
            return this;
        }
    }

    // View Button Editor
    class ViewButtonEditor extends DefaultCellEditor {
        private JButton button;
        private boolean isPushed;
        private JTable table;
        private int row;
        private User user;

        public ViewButtonEditor(JCheckBox checkBox, User user) {
            super(checkBox);
            this.user = user;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.table = table;
            this.row = row;
            button.setText("View Details");
            button.setBackground(new Color(0, 100, 0));
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed && table != null) {
                String orderIdStr = (String) table.getValueAt(row, 0);
                int orderId = Integer.parseInt(orderIdStr.substring(1));
                OrderDAO dao = new OrderDAO();
                Order order = dao.getOrderById(orderId);
                
                OrderDetailDialog details = new OrderDetailDialog((JFrame) SwingUtilities.getWindowAncestor(table), order, user);
                details.setVisible(true);
            }
            isPushed = false;
            return "View Details";
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}

// Order Detail Dialog
class OrderDetailDialog extends JDialog {
    public OrderDetailDialog(JFrame parent, Order order, User user) {
        super(parent, "Order Details #" + order.getOrderId(), true);
        setSize(700, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Order #" + order.getOrderId());
        StyleConfig.styleLargeHeading(titleLabel);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JLabel statusLabel = new JLabel(order.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusLabel.setForeground(order.getStatus().equalsIgnoreCase("Completed") ? new Color(0, 100, 0) : new Color(200, 50, 50));
        headerPanel.add(statusLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // Left Col: Order Info
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createTitledBorder("Order Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        addDetailRow(leftPanel, gbc, 0, "Date:", (order.getCreatedAt() != null ? order.getCreatedAt().toString() : "N/A"));
        addDetailRow(leftPanel, gbc, 1, "Total:", "PKR " + String.format("%.2f", order.getTotalPrice()));
        addDetailRow(leftPanel, gbc, 2, "Payment:", order.getPaymentMethod());
        addDetailRow(leftPanel, gbc, 3, "Delivery:", order.getDeliveryType());
        if ("Take Away".equalsIgnoreCase(order.getDeliveryType())) {
            addDetailRow(leftPanel, gbc, 4, "Token:", "#" + order.getTokenNumber());
        }

        // Right Col: Customer Info
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));
        
        addDetailRow(rightPanel, gbc, 0, "Name:", user.getName()); // Use Name not Username
        addDetailRow(rightPanel, gbc, 1, "Phone:", user.getPhone());
        addDetailRow(rightPanel, gbc, 2, "Email:", user.getEmail());
        addDetailRow(rightPanel, gbc, 3, "Address:", order.getAddress());

        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        // Item Table
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBorder(BorderFactory.createTitledBorder("Order Items"));
        itemPanel.setBackground(Color.WHITE);
        
        String[] itemCols = {"Product", "Customization", "Qty", "Price", "Subtotal"};
        DefaultTableModel itemModel = new DefaultTableModel(itemCols, 0);
        
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                itemModel.addRow(new Object[]{
                    item.getProductName(),
                    item.getCustomization().isEmpty() ? "-" : item.getCustomization(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getPrice() * item.getQuantity()
                });
            }
        }
        
        JTable itemTable = new JTable(itemModel);
        StyleConfig.styleTable(itemTable);
        itemPanel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // Main Center Panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(contentPanel, BorderLayout.NORTH);
        centerPanel.add(itemPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(new Color(245, 245, 250));
        JButton closeBtn = new JButton("Close Details");
        StyleConfig.stylePrimaryButton(closeBtn);
        closeBtn.addActionListener(e -> dispose());
        footerPanel.add(closeBtn);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int y, String label, String value) {
        gbc.gridx = 0; gbc.gridy = y;
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(l, gbc);
        
        gbc.gridx = 1;
        JLabel v = new JLabel(value != null ? value : "-");
        v.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(v, gbc);
    }
}

class CustomerButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public CustomerButtonRenderer() {
        setOpaque(true);
        setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        setText("Actions");
        setBackground(new Color(101, 67, 33));
        setForeground(Color.WHITE);
        setBorderPainted(false);
        setFocusPainted(false);
        return this;
    }
}

class CustomerButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private boolean isPushed;
    private int row;
    private AdminCustomerPanel parentPanel;
    private JTable table;

    public CustomerButtonEditor(JCheckBox checkBox, AdminCustomerPanel panel) {
        super(checkBox);
        this.parentPanel = panel;
        button = new JButton();
        button.setOpaque(true);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.addActionListener(e -> fireEditingStopped());
    }

    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        this.table = table;
        this.row = row;
        button.setText("Actions");
        button.setBackground(new Color(101, 67, 33));
        button.setForeground(Color.WHITE);
        isPushed = true;
        return button;
    }

    public Object getCellEditorValue() {
        if (isPushed && table != null) {
            try {
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                int userId = (Integer) model.getValueAt(row, 0);
                
                // Show options dialog
                String[] options = {"View Orders", "Delete Customer", "Cancel"};
                int choice = JOptionPane.showOptionDialog(
                    SwingUtilities.getWindowAncestor(table),
                    "What would you like to do with customer #" + userId + "?",
                    "Customer Options",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
                );
                
                if (choice == 0) {
                    parentPanel.viewCustomerOrders(userId);
                } else if (choice == 1) {
                    parentPanel.deleteCustomer(userId);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(table),
                        "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        isPushed = false;
        return "Actions";
    }

    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }
}
