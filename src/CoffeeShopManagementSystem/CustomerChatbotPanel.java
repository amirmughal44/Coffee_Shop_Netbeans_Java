package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.sql.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Customer Chatbot Panel - Customer support chatbot
 * Refactored for Checkbox-based interaction
 */
public class CustomerChatbotPanel extends JPanel {

    private User currentUser;
    private JTextArea responseArea;
    private List<JCheckBox> topicCheckBoxes;

    private static final Map<String, String> KNOWLEDGE_BASE = new HashMap<>();

    static {
        KNOWLEDGE_BASE.put("Order status",
                "You can check your order status in the 'My Orders' section based on your Order ID.");
        KNOWLEDGE_BASE.put("Delivery time",
                "Our standard delivery time is approximately 20-30 minutes depending on your location.");
        KNOWLEDGE_BASE.put("Payment methods",
                "We currently accept Cash on Delivery (COD). Credit card and online payments are coming soon!");
        KNOWLEDGE_BASE.put("Coffee types",
                "We serve Espresso, Cappuccino, Latte, Cold Coffee, and our specialty brews like Mocha and Cocoa Coffee.");
        KNOWLEDGE_BASE.put("Customization options",
                "You can customize your drink's size, sugar level, bean type, and add toppings like cream/syrup.");
        KNOWLEDGE_BASE.put("Operating hours",
                "We are open daily from 7:00 AM to 10:00 PM for both dine-in and delivery.");
    }

    public CustomerChatbotPanel(User user) {
        this.currentUser = user;
        // removed chatDAO

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250)); // Light gray background

        createUI();
    }

    private void createUI() {
        // --- Header Section with Greeting ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel greetingLabel = new JLabel("<html><center>Hello, " + currentUser.getUsername()
                + "! 👋<br>How can we help you today?</center></html>");
        greetingLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        greetingLabel.setForeground(new Color(101, 67, 33)); // Coffee brown
        greetingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(greetingLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // --- Main Content (Options + Response) ---
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // Options Panel (Center)
        JPanel optionsWrapper = new JPanel(new GridBagLayout());
        optionsWrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel optionsPanel = new JPanel(new GridLayout(0, 2, 20, 15)); // 2 columns
        optionsPanel.setOpaque(false);

        String[] topics = {
                "Order status", "Delivery time",
                "Payment methods", "Coffee types",
                "Customization options", "Operating hours"
        };

        topicCheckBoxes = new ArrayList<>();

        for (String topic : topics) {
            JCheckBox cb = new JCheckBox(topic);
            cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            cb.setForeground(new Color(60, 60, 60));
            cb.setOpaque(false);
            cb.setFocusPainted(false);
            optionsPanel.add(cb);
            topicCheckBoxes.add(cb);
        }

        optionsWrapper.add(optionsPanel, gbc);
        mainPanel.add(optionsWrapper, BorderLayout.NORTH);

        // Response Area
        responseArea = new JTextArea();
        responseArea.setEditable(false);
        responseArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        responseArea.setLineWrap(true);
        responseArea.setWrapStyleWord(true);
        responseArea.setBackground(new Color(255, 250, 240)); // Light cream BG
        responseArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(responseArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.setPreferredSize(new Dimension(500, 200));
        mainPanel.add(scrollPane, BorderLayout.CENTER); // Fill remaining space

        add(mainPanel, BorderLayout.CENTER);

        // --- Button Section ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setBackground(new Color(245, 245, 250));

        JButton askButton = new JButton("Get Answers");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(askButton);
        askButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        askButton.setPreferredSize(new Dimension(150, 45));
        askButton.addActionListener(e -> generateAnswers());

        JButton clearButton = new JButton("Clear / Reset");
        // Manual styling since styleSecondaryButton is missing
        clearButton.setBackground(new Color(139, 115, 85));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        clearButton.setFocusPainted(false);
        clearButton.setBorderPainted(false);
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearButton.setPreferredSize(new Dimension(150, 45));

        clearButton.addActionListener(e -> clearAll());

        buttonPanel.add(askButton);
        buttonPanel.add(clearButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void generateAnswers() {
        StringBuilder responseBuilder = new StringBuilder();
        boolean hasSelection = false;

        for (JCheckBox cb : topicCheckBoxes) {
            if (cb.isSelected()) {
                String topic = cb.getText();
                String answer = KNOWLEDGE_BASE.getOrDefault(topic, "Information currently unavailable.");

                responseBuilder.append(topic).append(":\n")
                        .append(answer).append("\n\n");
                hasSelection = true;
            }
        }

        if (!hasSelection) {
            responseArea.setText("Please select at least one topic above to get information.");
            responseArea.setForeground(Color.RED);
        } else {
            responseArea.setText(responseBuilder.toString());
            responseArea.setForeground(Color.BLACK);
            // After showing answer, we keep checkboxes checked as per user implication?
            // "give checkbox so if we select multiple option than chatbot have to ans all
            // the questions"
            // "and than any button click it removes their answer and uncheck the options"
            // -> This implies RESET does this.
        }
    }

    private void clearAll() {
        // Uncheck all
        for (JCheckBox cb : topicCheckBoxes) {
            cb.setSelected(false);
        }
        // Clear text
        responseArea.setText("");
    }

    public void refreshChat() {
        clearAll();
    }
}

// --- ChatMessage Model ---
class ChatMessage {
    private int messageId;
    private int userId;
    private String message;
    private String response;
    private java.sql.Timestamp createdAt;
    
    public ChatMessage() {}
    
    public ChatMessage(int userId, String message, String response) {
        this.userId = userId;
        this.message = message;
        this.response = response;
    }
    
    // Getters and Setters
    public int getMessageId() { return messageId; }
    public void setMessageId(int messageId) { this.messageId = messageId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    
    public java.sql.Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
}

// --- Chat DAO ---
class ChatDAO {
    
    // Save chat message
    public boolean saveMessage(ChatMessage chatMessage) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "INSERT INTO chat_messages (user_id, message, response) VALUES (?, ?, ?)";
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, chatMessage.getUserId());
            pstmt.setString(2, chatMessage.getMessage());
            pstmt.setString(3, chatMessage.getResponse());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    chatMessage.setMessageId(rs.getInt(1));
                }
                // Set created at timestamp
                chatMessage.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error saving chat message: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get chat history for user
    public List<ChatMessage> getChatHistory(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ChatMessage> messages = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return messages;
            }
            
            String sql = "SELECT * FROM chat_messages WHERE user_id = ? ORDER BY created_at ASC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                messages.add(mapResultSetToChatMessage(rs));
            }
            
            return messages;
        } catch (SQLException e) {
            System.err.println("Error getting chat history: " + e.getMessage());
            e.printStackTrace();
            return messages;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Generate chatbot response based on message content
    public String generateResponse(String userMessage, int userId) {
        String message = userMessage.toLowerCase().trim();
        
        // Check for order status
        if (message.contains("order") && (message.contains("status") || message.contains("where"))) {
            // Get user's latest order
            OrderDAO orderDAO = new OrderDAO();
            List<Order> orders = orderDAO.getOrdersByUser(userId);
            if (!orders.isEmpty()) {
                Order latestOrder = orders.get(0);
                return "Your order #" + latestOrder.getOrderId() + " is currently " + 
                       latestOrder.getStatus().toLowerCase() + ". " +
                       (latestOrder.getTokenNumber() != null ? "Token: #" + latestOrder.getTokenNumber() + ". " : "") +
                       (latestOrder.getTimerMinutes() != null ? "Estimated time: " + latestOrder.getTimerMinutes() + " minutes." : "");
            }
            return "You don't have any orders yet. Place an order to track its status!";
        }
        
        // Check for delivery time
        if (message.contains("delivery") || message.contains("time") || message.contains("how long")) {
            return "Home delivery usually takes 30 minutes. Take away orders are ready in approximately 15 minutes.";
        }
        
        // Check for payment
        if (message.contains("payment") || message.contains("pay") || message.contains("cash") || message.contains("card")) {
            return "We currently accept Cash on Delivery. Card payment options coming soon!";
        }
        
        // Check for coffee types/recommendations
        if (message.contains("coffee") && (message.contains("type") || message.contains("recommend") || 
            message.contains("what") || message.contains("have"))) {
            return "We have Hot Coffee, Cold Coffee, and Specialty drinks. " +
                   "You can customize your coffee with different beans, milk types, sugar levels, and more!";
        }
        
        // Check for customization
        if (message.contains("customize") || message.contains("customization")) {
            return "Yes! You can customize your coffee with:\n" +
                   "• Coffee Beans: Arabica or Robusta\n" +
                   "• Milk Type: Full Cream, Low Fat, Almond, or Soy\n" +
                   "• Sugar Level: No Sugar, Low, Medium, or High\n" +
                   "• Cream: Yes or No\n" +
                   "• Toppings: Chocolate, Caramel, or Whipped Cream\n" +
                   "• Size: Small, Medium, or Large";
        }
        
        // Check for hours
        if (message.contains("hour") || message.contains("open") || message.contains("close")) {
            return "We are open from 7 AM to 10 PM every day.";
        }
        
        // Check for menu
        if (message.contains("menu") || message.contains("what do you sell")) {
            return "We offer a variety of coffee drinks including Espresso, Cappuccino, Latte, Cold Coffee, and Special Brews. " +
                   "Browse our menu to see all available options!";
        }
        
        // Default response
        return "Sorry, I cannot understand that. Please try asking about:\n" +
               "• Order status\n" +
               "• Delivery time\n" +
               "• Payment methods\n" +
               "• Coffee types\n" +
               "• Customization options\n" +
               "• Operating hours\n" +
               "Or contact our support team for more help!";
    }
    
    // Helper method to map ResultSet to ChatMessage
    private ChatMessage mapResultSetToChatMessage(ResultSet rs) throws SQLException {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessageId(rs.getInt("message_id"));
        chatMessage.setUserId(rs.getInt("user_id"));
        chatMessage.setMessage(rs.getString("message"));
        chatMessage.setResponse(rs.getString("response"));
        chatMessage.setCreatedAt(rs.getTimestamp("created_at"));
        return chatMessage;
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

