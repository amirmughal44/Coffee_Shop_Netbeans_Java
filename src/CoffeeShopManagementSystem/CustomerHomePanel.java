package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer Home Panel - Displays products, banners, and categories
 * Refactored for Premium UI and Layout Stability
 */
public class CustomerHomePanel extends JPanel {

    private User currentUser;
    private CustomerFrame parentFrame;
    private JPanel productsContainer; // The container inside scrollpane
    private JPanel centerPanel; // Contains categories and products
    private JPanel bannerPanel;
    private JTextField searchField;
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private CartDAO cartDAO;
    private List<Product> allProducts;
    private List<Category> categories;
    private String currentSearchTerm = "";
    private int currentCategoryId = -1; // -1 for All

    public CustomerHomePanel(User user, CustomerFrame frame) {
        this.currentUser = user;
        this.parentFrame = frame;
        this.productDAO = new ProductDAO();
        this.categoryDAO = new CategoryDAO();
        this.cartDAO = new CartDAO();

        setLayout(new BorderLayout());
        setOpaque(false);

        createUI();
        loadData();
    }

    private void createUI() {
        // Main Content Panel that holds everything
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setOpaque(false);

        // 1. TOP SECTION: Banner
        bannerPanel = new JPanel(new BorderLayout());
        bannerPanel.setOpaque(false);
        bannerPanel.setPreferredSize(new Dimension(getWidth(), 220));
        mainContent.add(bannerPanel, BorderLayout.NORTH);

        // 2. CENTER SECTION: Categories, Search, and Products
        centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Control Bar (Categories + Search)
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setOpaque(false);

        // Categories Flow
        JPanel categoriesFlow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        categoriesFlow.setOpaque(false);
        categoriesFlow.setName("CategoriesPanel"); // For access
        controlPanel.add(categoriesFlow, BorderLayout.CENTER);

        // Search Box
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        // Use putClientProperty for placeholder if Swing implementation supports it
        // (often requires custom UI or FlatLaf)
        // Since we are pure Swing, we can't rely on it. We'll stick to a label aside or
        // just tooltip.
        searchField.setToolTipText("Search Coffee...");

        // Add listener for real-time search or enter key
        searchField.addActionListener(e -> performSearch());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                performSearch();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                performSearch();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                performSearch();
            }
        });

        JButton searchBtn = new JButton("🔍"); // Search Icon
        searchBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        searchBtn.setBackground(new Color(101, 67, 33));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchBtn.setFocusPainted(false);
        searchBtn.addActionListener(e -> performSearch());

        searchPanel.add(
                new JLabel("<html><span style='color:white; font-weight:bold; font-size:14px'>Search: </span></html>"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        controlPanel.add(searchPanel, BorderLayout.EAST);

        // Add Control Panel to Top of Center Panel
        centerPanel.add(controlPanel, BorderLayout.NORTH);

        // Products Grid Wrapper
        productsContainer = new JPanel(new GridBagLayout());
        productsContainer.setOpaque(false);

        // Scroll Pane for Products
        // IMPORTANT: Vertical scrolling only, never horizontal
        JScrollPane scrollPane = new JScrollPane(productsContainer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Smooth scrolling

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainContent.add(centerPanel, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Draw background image
        ImageIcon bgIcon = ImageLoader.loadCoffeeBackground();
        if (bgIcon != null) {
            Image bgImage = bgIcon.getImage();
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);

            // Dark Overlay for readability
            g2d.setColor(new Color(20, 10, 5, 180)); // Darker coffee overlay
            g2d.fillRect(0, 0, getWidth(), getHeight());
        } else {
            g.setColor(new Color(40, 25, 20));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void loadData() {
        loadBanners();
        loadCategories();
        loadProducts(); // Loads all initially
    }

    private void loadBanners() {
        bannerPanel.removeAll();

        JLabel bannerLabel = new JLabel();
        ImageIcon bannerIcon = ImageLoader.loadLoginPage(); // Using as banner per existing logic
        if (bannerIcon != null) {
            // Create a wide banner layout
            bannerLabel.setLayout(new BorderLayout());

            // Scale maintaining aspect ratio or fill? Fill looks better for banner
            Image img = bannerIcon.getImage();

            // Create a custom painted panel for the banner to handle resizing nicely
            JPanel bannerImgPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2d.drawImage(img, 0, 0, getWidth(), getHeight(), this);

                    // Gradient overlay for text pop
                    GradientPaint gp = new GradientPaint(
                            0, 0, new Color(0, 0, 0, 0),
                            0, getHeight(), new Color(0, 0, 0, 150));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            bannerImgPanel.setPreferredSize(new Dimension(getWidth(), 220));

            // Welcome Text on Banner
            JLabel welcomeText = new JLabel(
                    "<html><div style='text-align:center;'><h1 style='color:white; font-size:32px; font-family:Segoe UI'>Dream Brew Coffee</h1><p style='color:#ddd; font-size:16px;'>Experience the magic in every cup</p></div></html>");
            welcomeText.setHorizontalAlignment(SwingConstants.CENTER);
            bannerImgPanel.setLayout(new GridBagLayout());
            bannerImgPanel.add(welcomeText);

            bannerPanel.add(bannerImgPanel, BorderLayout.CENTER);
        } else {
            // Text Banner Fallback
            JPanel fallback = new JPanel();
            fallback.setBackground(new Color(101, 67, 33));
            fallback.add(new JLabel("Welcome to Dream Brew"));
            bannerPanel.add(fallback);
        }
        bannerPanel.revalidate();
    }

    private void loadCategories() {
        JPanel catPanel = (JPanel) ((JPanel) centerPanel.getComponent(0)).getComponent(0); // Navigation to flow panel
        catPanel.removeAll();

        categories = categoryDAO.getAllCategories();

        // "All" Button
        JButton allBtn = createCategoryButton("All", -1);
        catPanel.add(allBtn);

        for (Category c : categories) {
            JButton btn = createCategoryButton(c.getName(), c.getCategoryId());
            catPanel.add(btn);
        }
        catPanel.revalidate();
        catPanel.repaint();
    }

    private JButton createCategoryButton(String name, int id) {
        // Use HTML with explicit dark brown color for text
        String darkBrownHex = "#654321"; // Dark brown color in hex
        JButton btn = new JButton(
                "<html><center><span style='color:" + darkBrownHex + "'>" + name + "</span></center></html>");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 50));
        btn.setMinimumSize(new Dimension(140, 50));
        btn.setMaximumSize(new Dimension(140, 50));
        boolean isSelected = (currentCategoryId == id);

        if (isSelected) {
            btn.setBackground(new Color(210, 180, 140)); // Tan/Gold active
            btn.setForeground(new Color(101, 67, 33)); // Dark Brown Text
            // Update HTML for selected state with Dark Brown text
            btn.setText("<html><center><span style='color:" + darkBrownHex + "'>" + name + "</span></center></html>");
            btn.setBorder(BorderFactory.createLineBorder(new Color(139, 115, 85), 2));
        } else {
            btn.setBackground(new Color(245, 235, 220)); // Cream/Light Tan
            btn.setForeground(new Color(101, 67, 33)); // Dark Brown Text (High Readability)
            // Ensure HTML text is dark brown
            btn.setText("<html><center><span style='color:" + darkBrownHex + "'>" + name + "</span></center></html>");
            btn.setBorder(BorderFactory.createLineBorder(new Color(200, 190, 180), 1));
        }

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (currentCategoryId != id) {
                    btn.setBackground(new Color(210, 180, 140)); // Tan hover
                    btn.setForeground(new Color(101, 67, 33));
                    // Ensure dark brown text on hover
                    btn.setText("<html><center><span style='color:#654321'>" + name + "</span></center></html>");
                    btn.setBorder(BorderFactory.createLineBorder(new Color(139, 115, 85), 2));
                }
                SwingUtilities.invokeLater(() -> btn.repaint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (currentCategoryId != id) {
                    btn.setBackground(new Color(245, 235, 220)); // Restore Cream
                    btn.setForeground(new Color(101, 67, 33));
                    // Ensure dark brown text when not hovered
                    btn.setText("<html><center><span style='color:#654321'>" + name + "</span></center></html>");
                    btn.setBorder(BorderFactory.createLineBorder(new Color(200, 190, 180), 1));
                }
                SwingUtilities.invokeLater(() -> btn.repaint());
            }
        });

        btn.addActionListener(e -> {
            currentCategoryId = id;
            loadCategories(); // Refresh buttons state
            filterProducts(); // Apply filter
        });

        return btn;
    }

    private void performSearch() {
        currentSearchTerm = searchField.getText().trim();
        filterProducts();
    }

    private void filterProducts() {
        productsContainer.removeAll();

        List<Product> filtered;

        // 1. Get base list (Category or All)
        if (currentCategoryId == -1) {
            filtered = productDAO.getAvailableProducts();
        } else {
            filtered = productDAO.getProductsByCategory(currentCategoryId);
        }

        // 2. Apply Search Filter if exists
        if (!currentSearchTerm.isEmpty()) {
            String lowerTerm = currentSearchTerm.toLowerCase();
            filtered.removeIf(p -> !p.getName().toLowerCase().contains(lowerTerm) &&
                    !p.getDescription().toLowerCase().contains(lowerTerm));
        }

        displayProducts(filtered);
    }

    private void loadProducts() {
        productsContainer.removeAll();
        allProducts = productDAO.getAvailableProducts();
        displayProducts(allProducts);
    }

    private void displayProducts(List<Product> products) {
        if (products.isEmpty()) {
            JLabel empty = new JLabel("No coffee found matching your taste.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 20));
            empty.setForeground(Color.WHITE);
            productsContainer.add(empty);
        } else {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 15, 15, 15);
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.NORTHWEST;

            int cols = 3;
            // Calculate screen width to adjust cols? Fixed 3 is safe for now.

            int col = 0;
            int row = 0;

            for (Product p : products) {
                JPanel card = createProductCard(p);
                gbc.gridx = col;
                gbc.gridy = row;
                gbc.weightx = 0;
                gbc.weighty = 0;
                productsContainer.add(card, gbc);

                col++;
                if (col >= cols) {
                    col = 0;
                    row++;
                }
            }

            // Filler to push everything up-left
            GridBagConstraints filler = new GridBagConstraints();
            filler.gridx = cols;
            filler.gridy = row + 1;
            filler.weightx = 1.0;
            filler.weighty = 1.0;
            productsContainer.add(Box.createGlue(), filler);
        }

        productsContainer.revalidate();
        productsContainer.repaint();
    }

    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(280, 420)); // Compact but spacious
        card.setBackground(new Color(250, 248, 245));
        card.setBorder(BorderFactory.createLineBorder(new Color(139, 115, 85), 1));

        // Hover effect helper
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createLineBorder(new Color(210, 180, 140), 3));
                SwingUtilities.invokeLater(() -> card.repaint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createLineBorder(new Color(139, 115, 85), 1));
                SwingUtilities.invokeLater(() -> card.repaint());
            }
        });

        // Image Area
        JLabel imgLabel = new JLabel();
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(240, 235, 230));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(280, 200));

        ImageIcon icon = null;
        if (product.getImage() != null && !product.getImage().isEmpty()) {
            String imgName = product.getImage();
            // Handle full path or name only
            if (imgName.contains("/") || imgName.contains("\\")) {
                // Extract just the filename from path like "Image/filename.jpg"
                if (imgName.contains("Image/")) {
                    imgName = imgName.substring(imgName.indexOf("Image/") + 6);
                } else if (imgName.contains("Image\\")) {
                    imgName = imgName.substring(imgName.indexOf("Image\\") + 6);
                } else {
                    imgName = new java.io.File(imgName).getName();
                }
            }

            // Try loading with different methods
            icon = ImageLoader.loadScaledImage(imgName, 260, 190);

            // If not found, try without extension or with different extensions
            if (icon == null && imgName.contains(".")) {
                String nameWithoutExt = imgName.substring(0, imgName.lastIndexOf('.'));
                String[] extensions = { ".jpg", ".jpeg", ".png", ".JPG", ".JPEG", ".PNG" };
                for (String ext : extensions) {
                    icon = ImageLoader.loadScaledImage(nameWithoutExt + ext, 260, 190);
                    if (icon != null)
                        break;
                }
            }

            // If still not found, try loading from file system directly
            if (icon == null) {
                try {
                    java.io.File imgFile = new java.io.File("src/CoffeeShopManagementSystem/Image/" + imgName);
                    if (imgFile.exists()) {
                        ImageIcon fileIcon = new ImageIcon(imgFile.getAbsolutePath());
                        Image img = fileIcon.getImage().getScaledInstance(260, 190, Image.SCALE_SMOOTH);
                        icon = new ImageIcon(img);
                    }
                } catch (Exception e) {
                    // Ignore file system errors
                }
            }
        }

        if (icon != null) {
            imgLabel.setIcon(icon);
        } else {
            imgLabel.setText("☕");
            imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
            imgLabel.setForeground(new Color(101, 67, 33));
        }

        // Info Area
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(250, 248, 245));
        infoPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel nameLbl = new JLabel(product.getName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLbl.setForeground(new Color(50, 50, 50));
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel("<html><body style='width: 200px'>" + product.getDescription() + "</body></html>");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLbl.setForeground(Color.GRAY);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel priceLbl = new JLabel("PKR " + String.format("%.2f", product.getPrice()));
        priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLbl.setForeground(new Color(101, 67, 33));
        priceLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoPanel.add(nameLbl);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(descLbl);
        // Box vertical glue didn't pull price down in box layout sometimes if container
        // fixed?
        // Let's use strut instead if glue fails visually
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(priceLbl);

        // Actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionPanel.setBackground(new Color(250, 248, 245));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

        JButton addBtn = new JButton("Add to Cart");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(addBtn);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.addActionListener(e -> addToCart(product));

        actionPanel.add(addBtn);

        // Assembly
        card.add(imgLabel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.SOUTH);

        return card;
    }

    private void addToCart(Product product) {
        ProductCustomizationDialog dialog = new ProductCustomizationDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), product);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            CartItem cartItem = new CartItem(
                    currentUser.getUserId(),
                    product.getProductId(),
                    dialog.getQuantity(),
                    dialog.getCustomization());

            if (cartDAO.addToCart(cartItem)) {
                JOptionPane.showMessageDialog(this, "Added to cart!", "Success", JOptionPane.INFORMATION_MESSAGE);
                parentFrame.refreshCartBadge();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add to cart", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void searchProducts(String searchTerm) {
        searchField.setText(searchTerm);
        performSearch();
    }

    public void refreshProducts() {
        searchField.setText("");
        currentSearchTerm = "";
        currentCategoryId = -1;
        loadCategories(); // Reload categories too
        loadProducts(); // Reload all products
    }
}
