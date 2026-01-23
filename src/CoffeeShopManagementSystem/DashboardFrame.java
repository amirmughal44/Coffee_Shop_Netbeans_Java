package CoffeeShopManagementSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main Dashboard Frame for Admin
 * 
 * @author Dream Brew Coffee Shop
 */
public class DashboardFrame extends JFrame {

    private String username;
    private String loginType;
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JLabel usernameLabel;
    private JLabel loginTypeLabel;

    // Panels
    private DashboardPanel dashboardPanel;
    private OrderPanel orderPanel;
    private FoodMenuPanel foodMenuPanel;
    private SalesPanel salesPanel;
    // Admin-only panels
    private AdminCategoryPanel categoryPanel;
    private AdminFAQPanel faqPanel;
    private AdminCustomerPanel customerPanel;
    private AdminFeedbackPanel feedbackPanel;

    public DashboardFrame(String username, String loginType) {
        // ... (Constructor remains same)
        this.username = username;
        this.loginType = loginType;

        setTitle("Dream Brew Coffee Shop - Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                        DashboardFrame.this,
                        "Are you sure you want to sign out?",
                        "Sign Out",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (option == JOptionPane.YES_OPTION) {
                    DashboardFrame.this.dispose();
                    Main.loginFrame.setVisible(true);
                }
            }
        });

        createUI();
    }

    private void createUI() {
        // ... (Top panel remains same)
        setLayout(new BorderLayout());

        // Top panel with header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(101, 67, 33));
        topPanel.setPreferredSize(new Dimension(getWidth(), 80));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("Dream Brew Coffee Shop Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userInfoPanel.setBackground(new Color(101, 67, 33));
        usernameLabel = new JLabel("User: " + username);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameLabel.setForeground(Color.WHITE);
        loginTypeLabel = new JLabel(" | Type: " + loginType);
        loginTypeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginTypeLabel.setForeground(Color.WHITE);
        userInfoPanel.add(usernameLabel);
        userInfoPanel.add(loginTypeLabel);
        topPanel.add(userInfoPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Left sidebar with navigation buttons
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(240, 240, 240));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidebarPanel.setPreferredSize(new Dimension(200, 0));

        // Navigation buttons
        JButton dashboardBtn = createNavButton("Dashboard");
        dashboardBtn.addActionListener(e -> showPanel("DASHBOARD"));

        JButton orderBtn = createNavButton("Orders");
        orderBtn.addActionListener(e -> showPanel("ORDER"));

        JButton foodMenuBtn = createNavButton("Food Menu");
        foodMenuBtn.addActionListener(e -> showPanel("FOODMENU"));



        JButton salesBtn = createNavButton("Sales");
        salesBtn.addActionListener(e -> {
            if (loginType.equals("Admin")) {
                showPanel("SALES");
            } else {
                showAccessDenied();
            }
        });

        // Admin-only management buttons
        JButton categoryBtn = createNavButton("Categories");
        categoryBtn.addActionListener(e -> {
            if (loginType.equals("Admin")) {
                showPanel("CATEGORIES");
            } else {
                showAccessDenied();
            }
        });

        JButton faqBtn = createNavButton("FAQs");
        faqBtn.addActionListener(e -> {
            if (loginType.equals("Admin")) {
                showPanel("FAQS");
            } else {
                showAccessDenied();
            }
        });

        JButton customerBtn = createNavButton("Customers");
        customerBtn.addActionListener(e -> {
            if (loginType.equals("Admin")) {
                showPanel("CUSTOMERS");
            } else {
                showAccessDenied();
            }
        });

        JButton feedbackBtn = createNavButton("Feedback");
        feedbackBtn.addActionListener(e -> {
            if (loginType.equals("Admin")) {
                showPanel("FEEDBACK");
            } else {
                showAccessDenied();
            }
        });

        JButton signOutBtn = createNavButton("Sign Out");
        CoffeeShopManagementSystem.util.StyleConfig.styleDangerButton(signOutBtn);
        signOutBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 0, 0), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        signOutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                signOutBtn.setBackground(new Color(220, 70, 70));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                signOutBtn.setBackground(new Color(200, 50, 50));
            }
        });
        signOutBtn.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to sign out?",
                    "Sign Out",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                this.dispose();
                Main.loginFrame.setVisible(true);
            }
        });

        sidebarPanel.add(dashboardBtn);
        sidebarPanel.add(Box.createVerticalStrut(10));
        sidebarPanel.add(orderBtn);
        sidebarPanel.add(Box.createVerticalStrut(10));
        sidebarPanel.add(foodMenuBtn);
        sidebarPanel.add(Box.createVerticalStrut(10));
        sidebarPanel.add(salesBtn);
        
        // Admin-only buttons in sidebar
        if (loginType.equals("Admin")) {
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(categoryBtn);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(faqBtn);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(customerBtn);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(feedbackBtn);
        }
        sidebarPanel.add(Box.createVerticalGlue());
        sidebarPanel.add(signOutBtn);

        add(sidebarPanel, BorderLayout.WEST);

        // Main content area
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        // Initialize panels
        dashboardPanel = new DashboardPanel(loginType);
        orderPanel = new OrderPanel();
        foodMenuPanel = new FoodMenuPanel(loginType);
        salesPanel = new SalesPanel();

        // Admin-only panels
        if (loginType.equals("Admin")) {
            categoryPanel = new AdminCategoryPanel();
            faqPanel = new AdminFAQPanel();
            customerPanel = new AdminCustomerPanel();
            feedbackPanel = new AdminFeedbackPanel();
        }

        mainContentPanel.add(dashboardPanel, "DASHBOARD");
        mainContentPanel.add(orderPanel, "ORDER");
        mainContentPanel.add(foodMenuPanel, "FOODMENU");
        mainContentPanel.add(salesPanel, "SALES");

        if (loginType.equals("Admin")) {
            mainContentPanel.add(categoryPanel, "CATEGORIES");
            mainContentPanel.add(faqPanel, "FAQS");
            mainContentPanel.add(customerPanel, "CUSTOMERS");
            mainContentPanel.add(feedbackPanel, "FEEDBACK");
        }

        add(mainContentPanel, BorderLayout.CENTER);

        // Show dashboard by default
        showPanel("DASHBOARD");
    }

    // ... (createNavButton remains same)

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(new Color(250, 248, 245));
        btn.setForeground(new Color(101, 67, 33));
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 190, 180), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effects
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                // Tan/Gold background with Dark Brown text for better readability
                btn.setBackground(new Color(210, 180, 140));
                btn.setForeground(new Color(101, 67, 33));
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(101, 67, 33), 2),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(250, 248, 245));
                btn.setForeground(new Color(101, 67, 33));
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 190, 180), 1),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            }
        });

        return btn;
    }

    private void showPanel(String panelName) {
        cardLayout.show(mainContentPanel, panelName);
        // Refresh panels when showing them
        if (panelName.equals("SALES") && salesPanel != null) {
            salesPanel.refreshSales();
        }
        if (panelName.equals("DASHBOARD") && dashboardPanel != null) {
            dashboardPanel.loadData();
        }
        if (panelName.equals("FEEDBACK") && feedbackPanel != null) {
            feedbackPanel.refreshFeedback();
        }
    }

    private void showAccessDenied() {
        JOptionPane.showMessageDialog(
                this,
                "Access Denied! This feature is only available for Admin.",
                "Access Denied",
                JOptionPane.WARNING_MESSAGE);
    }
}
