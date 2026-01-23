package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Dashboard Panel showing statistics and overview
 * 
 * @author Dream Brew Coffee Shop
 */
public class DashboardPanel extends JPanel {
    
    private JLabel dateLabel;
    private JLabel timeLabel;
    private JLabel todaysOrderLabel;
    private JLabel todaysRevenueLabel;
    private JLabel pendingOrdersLabel;
    private JLabel completedOrdersLabel;
    private String loginType;
    private OrderDAO orderDAO;
    
    public DashboardPanel(String loginType) {
        this.loginType = loginType;
        this.orderDAO = new OrderDAO();
        
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createUI();
        startTimer();
        loadData();
    }
    
    private void createUI() {
        // Top panel with date and time
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 250));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel welcomeLabel = new JLabel("Welcome to Dream Brew Coffee Shop Dashboard");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(new Color(101, 67, 33));
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        timePanel.setBackground(new Color(245, 245, 250));
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        timeLabel.setForeground(new Color(101, 67, 33));
        
        timePanel.add(dateLabel);
        timePanel.add(new JLabel(" | "));
        timePanel.add(timeLabel);
        topPanel.add(timePanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Main content panel
        JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(new Color(245, 245, 250));
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
        
        // Statistics panel - First row
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setBackground(new Color(245, 245, 250));
        
        // Total Orders card
        JPanel orderCard = createStatCard("📦 Total Orders", "0", new Color(70, 130, 180));
        JPanel orderContentPanel = (JPanel) orderCard.getComponent(0);
        todaysOrderLabel = (JLabel) orderContentPanel.getComponent(1);
        statsPanel.add(orderCard);
        
        // Total Revenue card
        JPanel revenueCard = createStatCard("💰 Total Revenue", "PKR 0.00", new Color(34, 139, 34));
        JPanel revenueContentPanel = (JPanel) revenueCard.getComponent(0);
        todaysRevenueLabel = (JLabel) revenueContentPanel.getComponent(1);
        statsPanel.add(revenueCard);
        
        // Placeholder for third spot in first row
        statsPanel.add(new JPanel()); // Empty panel for layout
        
        // Additional statistics for Admin
        if (loginType.equals("Admin")) {
            // Pending Orders
            JPanel pendingCard = createStatCard("⏳ Pending Orders", "0", new Color(255, 193, 7));
            JPanel pendingContentPanel = (JPanel) pendingCard.getComponent(0);
            pendingOrdersLabel = (JLabel) pendingContentPanel.getComponent(1);
            statsPanel.add(pendingCard);
            
            // Completed Orders
            JPanel completedCard = createStatCard("✅ Completed Orders", "0", new Color(40, 167, 69));
            JPanel completedContentPanel = (JPanel) completedCard.getComponent(0);
            completedOrdersLabel = (JLabel) completedContentPanel.getComponent(1);
            statsPanel.add(completedCard);
            
            // Empty placeholder for alignment if needed
            statsPanel.add(new JPanel()); 
        } else {
            // For non-admin, add empty panels
            statsPanel.add(new JPanel());
            statsPanel.add(new JPanel());
            statsPanel.add(new JPanel());
        }
        
        mainContentPanel.add(statsPanel, BorderLayout.CENTER);
        add(mainContentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(250, 248, 245));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 3),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        // Add shadow effect with rounded corners appearance
        card.setPreferredSize(new Dimension(200, 150));
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                // Change border only or slight BG darkening, but keep text dark!
                // Currently text is already set to specific colors.
                // Let's just make the border thicker and maybe slight BG change to Tan
                card.setBackground(new Color(240, 230, 210)); // Slight Tan hover
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 4),
                    BorderFactory.createEmptyBorder(25, 25, 25, 25)
                ));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(250, 248, 245)); // Restore default
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 3),
                    BorderFactory.createEmptyBorder(25, 25, 25, 25)
                ));
            }
        });
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(new Color(101, 67, 33));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(new Color(101, 67, 33));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
        contentPanel.setBackground(new Color(250, 248, 245));
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(valueLabel, BorderLayout.CENTER);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void startTimer() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm:ss a");
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM, yyyy");
                    timeLabel.setText(timeFormat.format(new Date()));
                    dateLabel.setText(dateFormat.format(new Date()));
                });
            }
        }, 0, 1000);
    }
    
    public void loadData() {
        // Total orders
        int totalOrders = orderDAO.getTotalOrders();
        todaysOrderLabel.setText(String.valueOf(totalOrders));
        
        // Total revenue
        double revenue = orderDAO.getTotalRevenue();
        todaysRevenueLabel.setText("PKR " + String.format("%.2f", revenue));
        
        // Additional statistics for Admin
        if (loginType.equals("Admin")) {
            // Update additional statistics
            int pendingOrders = orderDAO.getOrdersByStatusCount("Pending");
            int completedOrders = orderDAO.getOrdersByStatusCount("Completed");
            
            // Update pending orders
            if (pendingOrdersLabel != null) {
                pendingOrdersLabel.setText(String.valueOf(pendingOrders));
            }
            
            // Update completed orders
            if (completedOrdersLabel != null) {
                completedOrdersLabel.setText(String.valueOf(completedOrders));
            }
        }
    }
}
