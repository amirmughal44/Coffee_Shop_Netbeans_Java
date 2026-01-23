package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Customer Cart Panel - Shopping cart management with checkout
 * Refactored for Premium UI and functional Pay Buttons
 */
public class CustomerCartPanel extends JPanel {

    private User currentUser;
    private CustomerFrame parentFrame;
    private CartDAO cartDAO;
    private OrderDAO orderDAO;
    private ProductDAO productDAO;
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private List<CartItem> cartItems;

    public CustomerCartPanel(User user, CustomerFrame frame) {
        this.currentUser = user;
        this.parentFrame = frame;
        this.cartDAO = new CartDAO();
        this.orderDAO = new OrderDAO();
        this.productDAO = new ProductDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        refreshCart();
    }

    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("My Shopping Cart");
        StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Cart table
        String[] columns = { "Product", "Quantity", "Customization", "Price", "Total", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Actions column only
            }
        };
        cartTable = new JTable(tableModel);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cartTable.setRowHeight(50);
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.setBackground(new Color(250, 248, 245));
        cartTable.getTableHeader().setBackground(new Color(245, 235, 220));
        cartTable.getTableHeader().setForeground(new Color(101, 67, 33));
        cartTable.setGridColor(new Color(200, 190, 180));

        // Custom renderer for actions column
        cartTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        cartTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox(), this));

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                "Cart Items",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(101, 67, 33)));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel - Total and Checkout
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 245, 250));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(new Color(245, 245, 250));
        totalLabel = new JLabel("Total: PKR 0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(new Color(101, 67, 33));
        StyleConfig.styleHeading(totalLabel);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalPanel.add(totalLabel);
        bottomPanel.add(totalPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 245, 250));

        JButton clearCartBtn = new JButton("Clear Cart");
        StyleConfig.stylePrimaryButton(clearCartBtn);
        clearCartBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clearCartBtn.setForeground(new Color(101, 67, 33));
        clearCartBtn.setPreferredSize(new Dimension(120, 40));
        clearCartBtn.addActionListener(e -> clearCart());

        JButton checkoutBtn = new JButton("Proceed to Checkout");
        StyleConfig.styleSuccessButton(checkoutBtn);
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        checkoutBtn.setForeground(new Color(0, 100, 0));
        checkoutBtn.setPreferredSize(new Dimension(220, 45));
        checkoutBtn.addActionListener(e -> proceedToCheckout());

        buttonPanel.add(clearCartBtn);
        buttonPanel.add(checkoutBtn);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void refreshCart() {
        cartItems = cartDAO.getCartItems(currentUser.getUserId());
        tableModel.setRowCount(0);

        double total = 0.0;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product != null) {
                double itemTotal = product.getPrice() * item.getQuantity();
                total += itemTotal;

                Object[] row = {
                        product.getName(),
                        item.getQuantity(),
                        item.getCustomization() != null ? (item.getCustomization().length() > 50
                                ? item.getCustomization().substring(0, 50) + "..."
                                : item.getCustomization()) : "None",
                        "PKR " + String.format("%.2f", product.getPrice()),
                        "PKR " + String.format("%.2f", itemTotal),
                        "Remove"
                };
                tableModel.addRow(row);
            }
        }

        totalLabel.setText("Total: PKR " + String.format("%.2f", total));
    }

    private void clearCart() {
        if (cartItems.isEmpty())
            return;

        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear your cart?",
                "Clear Cart",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            cartDAO.clearCart(currentUser.getUserId());
            refreshCart();
            JOptionPane.showMessageDialog(this, "Cart cleared!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void removeItemAt(int row) {
        if (row >= 0 && row < cartItems.size()) {
            CartItem item = cartItems.get(row);
            int option = JOptionPane.showConfirmDialog(this,
                    "Remove " + item.getProduct().getName() + " from cart?",
                    "Remove Item",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (option == JOptionPane.YES_OPTION) {
                cartDAO.removeFromCart(item.getCartId());
                refreshCart();
            }
        }
    }

    private void proceedToCheckout() {
        if (cartItems == null || cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Cart Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate cart items before checkout
        boolean hasValidItems = false;
        for (CartItem item : cartItems) {
            if (item.getProduct() != null && item.getQuantity() > 0) {
                hasValidItems = true;
                break;
            }
        }

        if (!hasValidItems) {
            JOptionPane.showMessageDialog(this,
                    "Your cart contains invalid items. Please refresh and try again.",
                    "Cart Error",
                    JOptionPane.ERROR_MESSAGE);
            refreshCart();
            return;
        }

        CheckoutDialog checkoutDialog = new CheckoutDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                currentUser,
                cartItems,
                cartDAO.getCartTotal(currentUser.getUserId()));
        checkoutDialog.setVisible(true);

        if (checkoutDialog.isOrderPlaced()) {
            refreshCart();
            parentFrame.showPanel("ORDERS");
            parentFrame.refreshCartBadge();
        }
    }

    // --- Inner Classes for Table Button ---

    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Remove");
            setBackground(new Color(200, 50, 50));
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setFocusPainted(false);
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private CustomerCartPanel panel;
        private boolean isPushed;
        private int row;

        public ButtonEditor(JCheckBox checkBox, CustomerCartPanel panel) {
            super(checkBox);
            this.panel = panel;
            button = new JButton("Remove");
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            button.setBackground(new Color(200, 50, 50));
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                panel.removeItemAt(row);
            }
            isPushed = false;
            return "Remove";
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}

/**
 * Checkout Dialog
 */
class CheckoutDialog extends JDialog {
    private User currentUser;
    private List<CartItem> cartItems;
    private double totalPrice;
    private boolean orderPlaced = false;

    private JComboBox<String> deliveryTypeCombo;
    private JTextArea addressArea;
    private JLabel addressLabel;
    private JRadioButton cashRadio;

    public CheckoutDialog(JFrame parent, User user, List<CartItem> items, double total) {
        super(parent, "Checkout & Payment", true);
        this.currentUser = user;
        this.cartItems = items;
        this.totalPrice = total;

        setSize(550, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        createUI();
    }

    private void createUI() {
        JPanel scrollablePanel = new JPanel();
        scrollablePanel.setLayout(new BoxLayout(scrollablePanel, BoxLayout.Y_AXIS));
        scrollablePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        scrollablePanel.setBackground(new Color(245, 245, 250));

        // 1. Order Summary
        JPanel summaryPanel = createSectionPanel("Order Summary");
        JTextArea summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        summaryArea.setBackground(new Color(255, 255, 255));
        summaryArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        StringBuilder summary = new StringBuilder();
        for (CartItem item : cartItems) {
            summary.append("• ").append(item.getProduct().getName())
                    .append(" x").append(item.getQuantity())
                    .append(" = PKR ").append(String.format("%.2f", item.getProduct().getPrice() * item.getQuantity()))
                    .append("\n");
        }
        summary.append("\nTotal: PKR ").append(String.format("%.2f", totalPrice));
        summaryArea.setText(summary.toString());
        summaryPanel.add(new JScrollPane(summaryArea));
        scrollablePanel.add(summaryPanel);
        scrollablePanel.add(Box.createVerticalStrut(15));

        // 2. Delivery Info
        JPanel deliveryPanel = createSectionPanel("Delivery Information");
        deliveryPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel typeLabel = new JLabel("Type:");
        StyleConfig.styleFormLabel(typeLabel);
        deliveryPanel.add(typeLabel, gbc);

        deliveryTypeCombo = new JComboBox<>(new String[] { "Home Delivery", "Take Away" });
        deliveryTypeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        deliveryTypeCombo.addActionListener(e -> updateAddressField());
        gbc.gridx = 1;
        deliveryPanel.add(deliveryTypeCombo, gbc);

        addressLabel = new JLabel("Address:");
        StyleConfig.styleFormLabel(addressLabel);
        gbc.gridx = 0;
        gbc.gridy = 1;
        deliveryPanel.add(addressLabel, gbc);

        addressArea = new JTextArea(3, 20);
        addressArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        addressArea.setLineWrap(true);
        addressArea.setBackground(Color.WHITE);
        addressArea.setBorder(BorderFactory.createLineBorder(new Color(139, 115, 85), 1));
        gbc.gridx = 1;
        deliveryPanel.add(addressArea, gbc);

        scrollablePanel.add(deliveryPanel);
        scrollablePanel.add(Box.createVerticalStrut(15));

        // 3. Payment Method
        JPanel paymentPanel = createSectionPanel("Payment Method");
        paymentPanel.setLayout(new GridBagLayout());
        GridBagConstraints pgbc = new GridBagConstraints();
        pgbc.insets = new Insets(5, 5, 5, 5);
        pgbc.anchor = GridBagConstraints.WEST;

        ButtonGroup paymentGroup = new ButtonGroup();
        cashRadio = new JRadioButton("Cash on Delivery");
        JRadioButton cardRadio = new JRadioButton("Credit/Debit Card");
        JRadioButton upiRadio = new JRadioButton("UPI Payment");
        JRadioButton walletRadio = new JRadioButton("Digital Wallet");

        cashRadio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cardRadio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        upiRadio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        walletRadio.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        cashRadio.setBackground(new Color(245, 245, 250));
        cardRadio.setBackground(new Color(245, 245, 250));
        upiRadio.setBackground(new Color(245, 245, 250));
        walletRadio.setBackground(new Color(245, 245, 250));

        cashRadio.setSelected(true);
        cardRadio.setEnabled(false);
        upiRadio.setEnabled(false);
        walletRadio.setEnabled(false);

        paymentGroup.add(cashRadio);
        paymentGroup.add(cardRadio);
        paymentGroup.add(upiRadio);
        paymentGroup.add(walletRadio);

        pgbc.gridx = 0;
        pgbc.gridy = 0;
        paymentPanel.add(cashRadio, pgbc);
        pgbc.gridy = 1;
        paymentPanel.add(cardRadio, pgbc);
        pgbc.gridy = 2;
        paymentPanel.add(upiRadio, pgbc);
        pgbc.gridy = 3;
        paymentPanel.add(walletRadio, pgbc);

        JLabel noteLabel = new JLabel(
                "<html><font color='red' size='2'>Note: Currently only Cash on Delivery is available. Other payment methods coming soon!</font></html>");
        pgbc.gridy = 4;
        pgbc.gridwidth = 2;
        paymentPanel.add(noteLabel, pgbc);

        scrollablePanel.add(paymentPanel);

        add(new JScrollPane(scrollablePanel), BorderLayout.CENTER);

        // Bottom Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        buttonPanel.setBackground(new Color(245, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton cancelBtn = new JButton("Cancel");
        StyleConfig.stylePrimaryButton(cancelBtn);
        cancelBtn.setBackground(new Color(240, 240, 240)); // Override specific background for cancel if needed or keep
                                                           // primary
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.addActionListener(e -> dispose());

        JButton confirmBtn = new JButton("Confirm Order");
        StyleConfig.styleSuccessButton(confirmBtn);
        confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        confirmBtn.setPreferredSize(new Dimension(150, 40));
        confirmBtn.addActionListener(e -> placeOrder());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(confirmBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        updateAddressField();
    }

    private JPanel createSectionPanel(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(250, 248, 245));
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                title,
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(101, 67, 33)));
        return p;
    }

    private void updateAddressField() {
        boolean isHome = "Home Delivery".equals(deliveryTypeCombo.getSelectedItem());
        addressLabel.setVisible(isHome);
        addressArea.setVisible(isHome);
        addressArea.setEnabled(isHome);
    }

    private void placeOrder() {
        String deliveryType = (String) deliveryTypeCombo.getSelectedItem();
        String address = addressArea.getText().trim();

        if ("Home Delivery".equals(deliveryType) && address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter delivery address!", "Missing Info",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Payment - Only Cash on Delivery is allowed
        String paymentMethod = "Cash on Delivery";

        // Force cash on delivery only
        if (!cashRadio.isSelected()) {
            JOptionPane.showMessageDialog(this,
                    "Currently only Cash on Delivery is available. Please select Cash on Delivery to proceed.",
                    "Payment Method Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Create Order
        String orderStatus = "Pending";

        Order order = new Order();
        order.setUserId(currentUser.getUserId());
        order.setDeliveryType(deliveryType);
        order.setAddress("Home Delivery".equals(deliveryType) ? address : "Take Away");
        order.setStatus(orderStatus);
        order.setTotalPrice(totalPrice);
        order.setPaymentMethod(paymentMethod);

        if ("Home Delivery".equals(deliveryType)) {
            order.setTimerMinutes(30);
        } else {
            order.setTimerMinutes(15);
            order.setTokenNumber((int) (Math.random() * 8999) + 1000);
        }

        OrderDAO orderDAO = new OrderDAO();
        int orderId = orderDAO.createOrder(order);

        if (orderId > 0) {
            // Add items
            for (CartItem ci : cartItems) {
                OrderItem oi = new OrderItem();
                oi.setOrderId(orderId);
                oi.setProductId(ci.getProductId());
                oi.setQuantity(ci.getQuantity());
                oi.setCustomization(ci.getCustomization());
                oi.setPrice(ci.getProduct().getPrice());
                orderDAO.addOrderItem(oi);
            }

            // Clear Cart
            new CartDAO().clearCart(currentUser.getUserId());

            orderPlaced = true;
            dispose(); // Close checkout dialog

            // Show Beautiful Success Dialog based on Type
            showOrderSuccessDialog(order);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to place order.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showOrderSuccessDialog(Order order) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Order Placed", true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());

        // Main Panel with Border
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(255, 250, 240));
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(101, 67, 33), 2));

        // Icon
        JLabel iconLabel = new JLabel("☕");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        mainPanel.add(iconLabel, BorderLayout.NORTH);

        // Message Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(255, 250, 240));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JLabel titleLabel = new JLabel("Order Successful!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(101, 67, 33));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(15));

        String messageText;
        String subMessageText;

        if ("Home Delivery".equals(order.getDeliveryType())) {
            messageText = "Your order will be delivered within 30 minutes.";
            subMessageText = "Enjoy your meal! 🚗💨";
        } else {
            messageText = "Here is your Token #" + order.getTokenNumber();
            subMessageText = "Please wait for your turn. 🎫";
        }

        JLabel msgLabel = new JLabel("<html><center>" + messageText + "</center></html>");
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(msgLabel);

        contentPanel.add(Box.createVerticalStrut(10));

        JLabel subMsgLabel = new JLabel("<html><center><i>" + subMessageText + "</i></center></html>");
        subMsgLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subMsgLabel.setForeground(new Color(100, 100, 100));
        subMsgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(subMsgLabel);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Button
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(255, 250, 240));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton okBtn = new JButton("OK, Great!");
        StyleConfig.styleSuccessButton(okBtn);
        okBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    public boolean isOrderPlaced() {
        return orderPlaced;
    }
}

/**
 * Order Confirmation / Status Window
 */
class OrderConfirmationDialog extends JDialog {
    private Order order;
    private JLabel timerLabel;
    private JLabel statusLabel;
    private Timer timer;
    private int remainingSeconds = 60;

    public OrderConfirmationDialog(JFrame parent, Order order, boolean cancellable) {
        super(parent, "Order Status", true);
        this.order = order;

        setSize(500, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        createUI();
        if ("Pending".equals(order.getStatus())) {
            startTimer();
        } else {
            timerLabel.setText("Order is " + order.getStatus());
            remainingSeconds = 0;
        }
    }

    private void createUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.setBackground(new Color(250, 248, 245));

        JLabel iconLbl = new JLabel("✅");
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(iconLbl);
        content.add(Box.createVerticalStrut(10));

        JLabel msgLbl = new JLabel("Thank You!");
        msgLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        msgLbl.setForeground(new Color(101, 67, 33));
        msgLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(msgLbl);

        content.add(Box.createVerticalStrut(20));

        statusLabel = new JLabel("Status: " + order.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(statusLabel);

        String timeText = order.getTokenNumber() != null ? "Token: #" + order.getTokenNumber()
                : "Est. Time: " + order.getTimerMinutes() + " mins";
        JLabel timeLbl = new JLabel(timeText);
        timeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        timeLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(timeLbl);

        content.add(Box.createVerticalStrut(20));

        timerLabel = new JLabel("You can cancel within 60s");
        timerLabel.setForeground(Color.RED);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(timerLabel);

        add(content, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(250, 248, 245));

        JButton closeBtn = new JButton("Close");
        StyleConfig.stylePrimaryButton(closeBtn);
        closeBtn.addActionListener(e -> dispose());
        btnPanel.add(closeBtn);

        JButton cancelBtn = new JButton("Cancel Order");
        StyleConfig.styleDangerButton(cancelBtn);
        cancelBtn.addActionListener(e -> cancelOrder());
        if ("Completed".equals(order.getStatus()))
            cancelBtn.setEnabled(false);

        btnPanel.add(cancelBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void startTimer() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (remainingSeconds > 0) {
                        timerLabel.setText("Cancel available for: " + remainingSeconds + "s");
                        remainingSeconds--;
                    } else {
                        timerLabel.setText("Cancellation window closed");
                        timerLabel.setForeground(Color.GRAY);
                        timer.cancel();
                    }
                });
            }
        }, 0, 1000);
    }

    // Simplified cancel logic for dialog
    private void cancelOrder() {
        if (remainingSeconds <= 0 && "Pending".equals(order.getStatus())) {
            JOptionPane.showMessageDialog(this, "Too late to cancel!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if ("Completed".equals(order.getStatus())) {
            JOptionPane.showMessageDialog(this, "Cannot cancel completed order!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int opt = JOptionPane.showConfirmDialog(this, "Really cancel?", "Cancel", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new OrderDAO().cancelOrder(order.getOrderId());
            JOptionPane.showMessageDialog(this, "Order Cancelled.");
            dispose();
        }
    }

    @Override
    public void dispose() {
        if (timer != null)
            timer.cancel();
        super.dispose();
    }
}

/**
 * CartItem Model Class
 * Represents an item in the shopping cart
 */
class CartItem {
    private int cartId;
    private int userId;
    private int productId;
    private int quantity;
    private String customization;
    private Product product; // Full product details
    
    public CartItem() {}
    
    public CartItem(int userId, int productId, int quantity, String customization) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.customization = customization;
    }
    
    // Getters and Setters
    public int getCartId() { return cartId; }
    public void setCartId(int cartId) { this.cartId = cartId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public String getCustomization() { return customization; }
    public void setCustomization(String customization) { this.customization = customization; }
    
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    
    public double getTotalPrice() {
        return product != null ? product.getPrice() * quantity : 0;
    }
}

/**
 * Data Access Object for Cart operations (MySQL)
 */
class CartDAO {
    
    // Add item to cart
    public boolean addToCart(CartItem item) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            // Check if product is available
            ProductDAO productDAO = new ProductDAO();
            Product product = productDAO.getProductById(item.getProductId());
            if (product == null || !product.isAvailable()) {
                return false;
            }
            
            // Check if item already exists in cart with same customization
            String checkSql = "SELECT cart_id, quantity FROM cart " +
                             "WHERE user_id = ? AND product_id = ? AND customization = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, item.getUserId());
            checkStmt.setInt(2, item.getProductId());
            checkStmt.setString(3, item.getCustomization() != null ? item.getCustomization() : "");
            rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                // Update quantity
                int cartId = rs.getInt("cart_id");
                int currentQuantity = rs.getInt("quantity");
                checkStmt.close();
                rs.close();
                
                return updateCartQuantity(cartId, currentQuantity + item.getQuantity());
            }
            
            checkStmt.close();
            if (rs != null) rs.close();
            
            // Insert new item
            String sql = "INSERT INTO cart (user_id, product_id, quantity, customization) " +
                        "VALUES (?, ?, ?, ?)";
            
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, item.getUserId());
            pstmt.setInt(2, item.getProductId());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setString(4, item.getCustomization());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    item.setCartId(generatedKeys.getInt(1));
                }
                item.setProduct(product);
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error adding to cart: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get cart items for user
    public List<CartItem> getCartItems(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<CartItem> cartItems = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return cartItems;
            }
            
            String sql = "SELECT c.*, p.product_id, p.name, p.description, p.price, p.image, p.available, p.category_id " +
                        "FROM cart c " +
                        "INNER JOIN products p ON c.product_id = p.product_id " +
                        "WHERE c.user_id = ? AND p.available = TRUE " +
                        "ORDER BY c.cart_id";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                CartItem item = new CartItem();
                item.setCartId(rs.getInt("cart_id"));
                item.setUserId(rs.getInt("user_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                item.setCustomization(rs.getString("customization"));
                
                // Create product object
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setPrice(rs.getDouble("price"));
                product.setImage(rs.getString("image"));
                product.setAvailable(rs.getBoolean("available"));
                product.setCategoryId(rs.getInt("category_id"));
                
                item.setProduct(product);
                cartItems.add(item);
            }
            
            return cartItems;
        } catch (SQLException e) {
            System.err.println("Error getting cart items: " + e.getMessage());
            e.printStackTrace();
            return cartItems;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update cart item quantity
    public boolean updateCartQuantity(int cartId, int quantity) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            if (quantity <= 0) {
                return removeFromCart(cartId);
            }
            
            String sql = "UPDATE cart SET quantity = ? WHERE cart_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, cartId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating cart quantity: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Remove item from cart
    public boolean removeFromCart(int cartId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM cart WHERE cart_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, cartId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error removing from cart: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Clear user's cart
    public boolean clearCart(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM cart WHERE user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error clearing cart: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get cart count for user
    public int getCartCount(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return 0;
            }
            
            String sql = "SELECT COUNT(*) as count FROM cart c " +
                        "INNER JOIN products p ON c.product_id = p.product_id " +
                        "WHERE c.user_id = ? AND p.available = TRUE";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
            return 0;
        } catch (SQLException e) {
            System.err.println("Error getting cart count: " + e.getMessage());
            e.printStackTrace();
            return 0;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get cart total price
    public double getCartTotal(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return 0.0;
            }
            
            String sql = "SELECT COALESCE(SUM(p.price * c.quantity), 0) as total " +
                        "FROM cart c " +
                        "INNER JOIN products p ON c.product_id = p.product_id " +
                        "WHERE c.user_id = ? AND p.available = TRUE";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
            return 0.0;
        } catch (SQLException e) {
            System.err.println("Error getting cart total: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) { try { rs.close(); } catch (SQLException e) { e.printStackTrace(); } }
        if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { e.printStackTrace(); } }
        DatabaseConnection.closeConnection(conn);
    }
}

