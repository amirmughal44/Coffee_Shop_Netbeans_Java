package CoffeeShopManagementSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Main Customer Frame - Customer Dashboard
 * Refactored for Premium UI, Stability, and Independent State
 * 
 * @author Dream Brew Coffee Shop
 */
public class CustomerFrame extends JFrame {

    private User currentUser;
    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    // Panels
    private CustomerHomePanel homePanel;
    private CustomerCartPanel cartPanel;
    private CustomerOrderHistoryPanel orderHistoryPanel;
    private CustomerProfilePanel profilePanel;
    private CustomerChatbotPanel chatbotPanel;
    private CustomerFAQPanel faqPanel;
    private CustomerFeedbackPanel feedbackPanel;

    public CustomerFrame(User user) {
        this.currentUser = user;

        setTitle("Dream Brew Coffee Shop - Welcome " + user.getUsername());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Safe close
        setSize(1400, 900);
        setLocationRelativeTo(null);

        // Icon
        ImageIcon icon = CoffeeShopManagementSystem.util.ImageLoader.loadLogo();
        if (icon != null) {
            setIconImage(icon.getImage());
        }

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                performLogout();
            }
        });

        createUI();
    }

    private java.util.Timer notificationTimer;
    private java.util.Set<Integer> knownCancelledOrders = new java.util.HashSet<>();

    // ... (CustomerFrame constructor)

    private void createUI() {
        setLayout(new BorderLayout());

        // Background
        setContentPane(new BackgroundPanel());
        getContentPane().setLayout(new BorderLayout());

        // Top Header
        JPanel headerPanel = createHeaderPanel();
        getContentPane().add(headerPanel, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebarPanel = createSidebarPanel();
        getContentPane().add(sidebarPanel, BorderLayout.WEST);

        // Main Content
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setOpaque(false);

        // Initialize Panels
        homePanel = new CustomerHomePanel(currentUser, this);
        cartPanel = new CustomerCartPanel(currentUser, this);
        orderHistoryPanel = new CustomerOrderHistoryPanel(currentUser);
        profilePanel = new CustomerProfilePanel(currentUser);
        chatbotPanel = new CustomerChatbotPanel(currentUser);
        faqPanel = new CustomerFAQPanel();
        feedbackPanel = new CustomerFeedbackPanel(currentUser);

        mainContentPanel.add(homePanel, "HOME");
        mainContentPanel.add(cartPanel, "CART");
        mainContentPanel.add(orderHistoryPanel, "ORDERS");
        mainContentPanel.add(profilePanel, "PROFILE");
        mainContentPanel.add(chatbotPanel, "CHATBOT");
        mainContentPanel.add(faqPanel, "FAQ");
        mainContentPanel.add(feedbackPanel, "FEEDBACK");

        getContentPane().add(mainContentPanel, BorderLayout.CENTER);

        // Default View
        showPanel("HOME");

        // Start Notification System
        startNotificationSystem();
    }

    private void startNotificationSystem() {
        // First load all existing cancelled orders to avoid spamming alerts for old
        // history
        OrderDAO orderDAO = new OrderDAO();
        java.util.List<Order> initialOrders = orderDAO
                .getOrdersByUser(currentUser.getUserId());
        for (Order o : initialOrders) {
            if ("Cancelled".equalsIgnoreCase(o.getStatus())) {
                knownCancelledOrders.add(o.getOrderId());
            }
        }

        // Start polling timer
        notificationTimer = new java.util.Timer(true);
        notificationTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                try {
                    java.util.List<Order> orders = orderDAO
                            .getOrdersByUser(currentUser.getUserId());
                    for (Order o : orders) {
                        if ("Cancelled".equalsIgnoreCase(o.getStatus())) {
                            if (!knownCancelledOrders.contains(o.getOrderId())) {
                                // New cancellation detected!
                                knownCancelledOrders.add(o.getOrderId());
                                SwingUtilities.invokeLater(() -> {
                                    JOptionPane.showMessageDialog(CustomerFrame.this,
                                            "🔔 Notification:\nYour Order #" + o.getOrderId()
                                                    + " has been cancelled by the Admin.\nPlease check 'My Orders' for details.",
                                            "Order Cancelled",
                                            JOptionPane.INFORMATION_MESSAGE);
                                    // Also refresh orders panel if visible
                                    orderHistoryPanel.refreshOrders();
                                });
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 10000, 10000); // Check every 10 seconds
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(101, 67, 33));
        header.setPreferredSize(new Dimension(getWidth(), 70));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Left: Branding
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        brandPanel.setOpaque(false);

        ImageIcon logoIcon = CoffeeShopManagementSystem.util.ImageLoader.loadLogo(40, 40);
        JLabel logoLbl = new JLabel();
        if (logoIcon != null)
            logoLbl.setIcon(logoIcon);

        JLabel titleLbl = new JLabel("Dream Brew");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(Color.WHITE);

        brandPanel.add(logoLbl);
        brandPanel.add(titleLbl);
        header.add(brandPanel, BorderLayout.WEST);

        // Right: Profile & Cart
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        rightPanel.setOpaque(false);

        JButton cartBtn = createHeaderButton("Cart", "🛒");
        cartBtn.addActionListener(e -> {
            cartPanel.refreshCart();
            showPanel("CART");
        });

        JButton profileBtn = createHeaderButton(currentUser.getUsername(), "👤");
        profileBtn.addActionListener(e -> {
            homePanel.refreshProducts(); // Refresh products when navigating
            showPanel("PROFILE");
        });

        rightPanel.add(cartBtn);
        rightPanel.add(profileBtn);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private JButton createHeaderButton(String text, String emoji) {
        JButton btn = new JButton(emoji + " " + text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(101, 67, 33));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorderPainted(false);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(139, 115, 85));
                SwingUtilities.invokeLater(() -> btn.repaint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(101, 67, 33));
                SwingUtilities.invokeLater(() -> btn.repaint());
            }
        });
        return btn;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidebar.setPreferredSize(new Dimension(240, 0));

        sidebar.add(createNavButton("Home", "🏠", "HOME"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("Menu", "☕", "HOME"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("My Cart", "🛒", "CART"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("My Orders", "📜", "ORDERS"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("Profile", "👤", "PROFILE"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("Chat Support", "💬", "CHATBOT"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("Feedback", "📝", "FEEDBACK"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavButton("FAQs", "❓", "FAQ"));

        sidebar.add(Box.createVerticalGlue());

        // Logout
        SidebarButton logoutBtn = new SidebarButton("🚪 Logout");
        logoutBtn.setNormalColors(new Color(200, 60, 60), Color.WHITE);
        logoutBtn.setHoverColors(new Color(220, 80, 80), Color.WHITE);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> performLogout());

        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JButton createNavButton(String text, String icon, String panelName) {
        SidebarButton btn = new SidebarButton(icon + "  " + text);
        btn.addActionListener(e -> {
            if (panelName.equals("HOME")) {
                homePanel.refreshProducts();
            }
            if (panelName.equals("CART")) {
                cartPanel.refreshCart();
            }
            if (panelName.equals("ORDERS")) {
                orderHistoryPanel.refreshOrders();
            }
            if (panelName.equals("FEEDBACK")) {
                feedbackPanel.refreshFeedback();
            }
            showPanel(panelName);
        });
        return btn;
    }

    private void performLogout() {
        int option = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to sign out?", "Sign Out",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            this.dispose();
            LoginFrame newLogin = new LoginFrame();
            Main.loginFrame = newLogin;
            newLogin.setVisible(true);
        }
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainContentPanel, panelName);
    }

    public void refreshCartBadge() {
        cartPanel.refreshCart();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // Custom Sidebar Button to fix Glitches
    private static class SidebarButton extends JButton {
        private Color normalBg = new Color(255, 255, 255, 230);
        private Color hoverBg = new Color(255, 255, 255);
        private Color normalFg = new Color(101, 67, 33);
        private Color hoverFg = new Color(139, 115, 85);
        private boolean hovered = false;

        public SidebarButton(String text) {
            super(text);
            setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
            setForeground(normalFg);
            setMaximumSize(new Dimension(220, 45));
            setPreferredSize(new Dimension(220, 45));
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(139, 115, 85), 1),
                    BorderFactory.createEmptyBorder(0, 15, 0, 0)));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setNormalColors(Color bg, Color fg) {
            this.normalBg = bg;
            this.normalFg = fg;
            setForeground(fg);
            repaint();
        }

        public void setHoverColors(Color bg, Color fg) {
            this.hoverBg = bg;
            this.hoverFg = fg;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (hovered) {
                g2d.setColor(hoverBg);
                setForeground(hoverFg);
            } else {
                g2d.setColor(normalBg);
                setForeground(normalFg);
            }

            // Draw rounded background
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

            g2d.dispose();
            super.paintComponent(g);
        }
    }

    private class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ImageIcon bgIcon = CoffeeShopManagementSystem.util.ImageLoader.loadCoffeeBackground();
            if (bgIcon != null) {
                Image bgImage = bgIcon.getImage();
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                g2d.setColor(new Color(0, 0, 0, 40));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            } else {
                g.setColor(new Color(230, 230, 230));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}
