package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Food Menu Panel for managing menu items
 * 
 * @author Dream Brew Coffee Shop
 */
public class FoodMenuPanel extends JPanel {
    
    private JTable foodTable;
    private DefaultTableModel foodTableModel;
    private JTextField productIDField;
    private JTextField productNameField;
    private JTextField productPriceField;
    private JTextField productQuantityField;
    private JComboBox<String> productTypeCombo;
    private JLabel imageLabel;
    private File selectedImageFile;
    private String loginType;
    private ProductDAO productDAO;
    
    public FoodMenuPanel(String loginType) {
        this.loginType = loginType;
        this.productDAO = new ProductDAO();
        
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createUI();
        loadFoodData();
    }
    
    private void createUI() {
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(245, 245, 250));
        
        JLabel titleLabel = new JLabel("Food Menu Management");
        StyleConfig.styleLargeHeading(titleLabel);
        topPanel.add(titleLabel);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Main panel with form and table
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainPanel.setBackground(new Color(245, 245, 250));
        
        // Left panel - Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(250, 248, 245));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add/Edit Product"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Fill width
        gbc.weightx = 1.0; // Distribute space
        
        // Product ID (Read Only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel productIdLabel = new JLabel("Product ID:");
        StyleConfig.styleFormLabel(productIdLabel);
        formPanel.add(productIdLabel, gbc);
        productIDField = new JTextField("Auto-Generated");
        StyleConfig.styleTextField(productIDField);
        productIDField.setPreferredSize(new Dimension(350, 45)); // Increased Width & Height
        productIDField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(productIDField, gbc);
        
        // Product Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel productNameLabel = new JLabel("Product Name:");
        StyleConfig.styleFormLabel(productNameLabel);
        formPanel.add(productNameLabel, gbc);
        productNameField = new JTextField();
        StyleConfig.styleTextField(productNameField);
        productNameField.setPreferredSize(new Dimension(350, 45)); // Increased Width & Height
        gbc.gridx = 1;
        formPanel.add(productNameField, gbc);
        
        // Product Price
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel priceLabel = new JLabel("Price:");
        StyleConfig.styleFormLabel(priceLabel);
        formPanel.add(priceLabel, gbc);
        productPriceField = new JTextField();
        StyleConfig.styleTextField(productPriceField);
        productPriceField.setPreferredSize(new Dimension(350, 45)); // Increased Width & Height
        gbc.gridx = 1;
        formPanel.add(productPriceField, gbc);

        // Product Quantity
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel quantityLabel = new JLabel("Quantity:");
        StyleConfig.styleFormLabel(quantityLabel);
        formPanel.add(quantityLabel, gbc);
        productQuantityField = new JTextField();
        StyleConfig.styleTextField(productQuantityField);
        productQuantityField.setPreferredSize(new Dimension(350, 45)); 
        gbc.gridx = 1;
        formPanel.add(productQuantityField, gbc);
        
        // Product Type
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel typeLabel = new JLabel("Type:");
        StyleConfig.styleFormLabel(typeLabel);
        formPanel.add(typeLabel, gbc);
        String[] types = {"Hot Coffee", "Cold Coffee", "Specialty", "Snacks"};
        productTypeCombo = new JComboBox<>(types);
        productTypeCombo.setPreferredSize(new Dimension(350, 45)); // Match text field size
        productTypeCombo.setBackground(Color.WHITE);
        productTypeCombo.setForeground(Color.BLACK);
        gbc.gridx = 1;
        formPanel.add(productTypeCombo, gbc);
        
        // Image
        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel imageLabel2 = new JLabel("Image:");
        StyleConfig.styleFormLabel(imageLabel2);
        formPanel.add(imageLabel2, gbc);
        imageLabel = new JLabel("No image selected");
        imageLabel.setPreferredSize(new Dimension(200, 150));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 1;
        formPanel.add(imageLabel, gbc);
        
        JButton chooseImageBtn = new JButton("Choose Image");
        StyleConfig.stylePrimaryButton(chooseImageBtn);
        chooseImageBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        chooseImageBtn.setForeground(new Color(101, 67, 33));
        chooseImageBtn.addActionListener(e -> chooseImage());
        gbc.gridy = 6;
        formPanel.add(chooseImageBtn, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(250, 248, 245));
        
        JButton addButton = new JButton("Add Product");
        StyleConfig.styleSuccessButton(addButton);
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setForeground(new Color(0, 100, 0));
        addButton.addActionListener(e -> addProduct());
        
        JButton deleteButton = new JButton("Delete Product");
        StyleConfig.styleDangerButton(deleteButton);
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteButton.setForeground(new Color(139, 0, 0));
        deleteButton.addActionListener(e -> deleteProduct());
        
        JButton clearButton = new JButton("Clear");
        StyleConfig.stylePrimaryButton(clearButton);
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clearButton.setForeground(new Color(101, 67, 33));
        clearButton.addActionListener(e -> clearFields());
        
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        
        // Right panel - Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(250, 248, 245));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Menu Items"));
        
        String[] columns = {"ID", "Name", "Type", "Price", "Qty"};
        foodTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        foodTable = new JTable(foodTableModel);
        foodTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        StyleConfig.styleTable(foodTable);
        
        JScrollPane scrollPane = new JScrollPane(foodTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(formPanel);
        mainPanel.add(tablePanel);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void chooseImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".jpg") ||
                       f.getName().toLowerCase().endsWith(".jpeg") ||
                       f.getName().toLowerCase().endsWith(".png");
            }
            
            @Override
            public String getDescription() {
                return "Image Files (*.jpg, *.jpeg, *.png)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fileChooser.getSelectedFile();
            imageLabel.setText(selectedImageFile.getName());
            // Preview image
            ImageIcon icon = new ImageIcon(selectedImageFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
        }
    }
    
    private void addProduct() {
        String productName = productNameField.getText().trim();
        String priceText = productPriceField.getText().trim();
        String quantityText = productQuantityField.getText().trim();
        String productType = (String) productTypeCombo.getSelectedItem();
        
        // Validation
        if (productName.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields (Image is optional)", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (productName.length() < 2) {
            JOptionPane.showMessageDialog(this, "Product name must be at least 2 characters long", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            double productPrice = Double.parseDouble(priceText);
            int productQuantity = Integer.parseInt(quantityText);

            if (productPrice <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than zero", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (productQuantity < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (productPrice > 100000) {
                JOptionPane.showMessageDialog(this, "Price seems too high. Please verify the amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String imagePath = "default.jpg"; // Default image name only
            if (selectedImageFile != null) {
                try {
                    // Copy image to project folder
                    File destDir = new File("src/CoffeeShopManagementSystem/Image");
                    if (!destDir.exists()) {
                        destDir.mkdirs();
                    }
                    
                    // Generate unique filename if file already exists
                    String fileName = selectedImageFile.getName();
                    File destFile = new File(destDir, fileName);
                    int counter = 1;
                    while (destFile.exists()) {
                        String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
                        String ext = fileName.substring(fileName.lastIndexOf('.'));
                        fileName = nameWithoutExt + "_" + counter + ext;
                        destFile = new File(destDir, fileName);
                        counter++;
                    }
                    
                    // Read file into memory first (handles OneDrive files better)
                    try (InputStream in = new FileInputStream(selectedImageFile);
                          OutputStream out = new FileOutputStream(destFile)) {
                        byte[] buffer = new byte[8192];
                        int bytesRead;
                        while ((bytesRead = in.read(buffer)) != -1) {
                            out.write(buffer, 0, bytesRead);
                        }
                    }
                    
                    imagePath = fileName; // Store just filename, ImageLoader will handle the path
                } catch (Exception e) {
                    // If image copy fails, use default image but still add the product
                    JOptionPane.showMessageDialog(this, 
                        "Warning: Could not copy image file. Using default image.\n" + 
                        "Error: " + e.getMessage() + "\n\n" +
                        "Tip: Try copying the image to a local folder first, then select it.", 
                        "Image Copy Warning", 
                        JOptionPane.WARNING_MESSAGE);
                    imagePath = "default.jpg"; // Just filename
                }
            }
            
            Product product = new Product(productName, "Fresh " + productType, productPrice, productQuantity, 0, imagePath);
            product.setCategoryName(productType);
            
            // Determine category ID based on type (Simplification)
            if (productType.equals("Hot Coffee")) product.setCategoryId(1);
            else if (productType.equals("Cold Coffee")) product.setCategoryId(2);
            else if (productType.equals("Specialty")) product.setCategoryId(3);
            else product.setCategoryId(1);
            
            if (productDAO.createProduct(product)) {
                JOptionPane.showMessageDialog(this, "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadFoodData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add product", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid fields: Price must be a number, Quantity must be an integer.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void deleteProduct() {
        int selectedRow = foodTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int productID = (Integer) foodTableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (productDAO.deleteProduct(productID)) {
                JOptionPane.showMessageDialog(this, "Product deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadFoodData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete product.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void clearFields() {
        productIDField.setText("Auto-Generated");
        productNameField.setText("");
        productPriceField.setText("");
        productQuantityField.setText("");
        productTypeCombo.setSelectedIndex(0);
        imageLabel.setText("No image selected");
        imageLabel.setIcon(null);
        selectedImageFile = null;
    }
    
    private void loadFoodData() {
        List<Product> products = productDAO.getAllProducts();
        foodTableModel.setRowCount(0);
        
        for (Product p : products) {
            Object[] row = {
                p.getProductId(),
                p.getName(),
                p.getCategoryName(),
                p.getPrice(),
                p.getQuantity()
            };
            foodTableModel.addRow(row);
        }
    }
}

// --- Product Model ---
class Product {
    private int productId;
    private String name;
    private String description;
    private double price;
    private int quantity;
    private int categoryId;
    private String image;
    private boolean available;
    private String categoryName; // For display purposes
    
    public Product() {}
    
    public Product(String name, String description, double price, int quantity, int categoryId, String image) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.categoryId = categoryId;
        this.image = image;
        this.available = true;
    }
    
    // Getters and Setters
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}

// --- Product DAO ---

