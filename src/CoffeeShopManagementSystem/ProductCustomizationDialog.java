package CoffeeShopManagementSystem;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for customizing coffee products
 */
public class ProductCustomizationDialog extends JDialog {

    private Product product;
    private int quantity = 1;
    private String customization = "";
    private boolean confirmed = false;

    private JComboBox<String> beansCombo;
    private JComboBox<String> milkCombo;
    private JComboBox<String> sugarCombo;
    private JComboBox<String> creamCombo;
    private JComboBox<String> toppingsCombo;
    private JComboBox<String> sizeCombo;
    private JSpinner quantitySpinner;

    public ProductCustomizationDialog(JFrame parent, Product product) {
        super(parent, "Customize Your Coffee", true);
        this.product = product;

        setSize(500, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        createUI();
    }

    private void createUI() {
        // Main Container
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(255, 250, 240)); // Creamy background

        // Product Header Panel
        JPanel productPanel = new JPanel();
        productPanel.setLayout(new BoxLayout(productPanel, BoxLayout.Y_AXIS));
        productPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(210, 180, 140))); // Separator line
        productPanel.setBackground(new Color(255, 250, 240));

        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(new Color(101, 67, 33)); // Coffee brown
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        productPanel.add(nameLabel);

        productPanel.add(Box.createVerticalStrut(5));

        JLabel priceLabel = new JLabel("Price: PKR " + String.format("%.2f", product.getPrice()));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLabel.setForeground(new Color(139, 69, 19)); // Saddle brown
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        productPanel.add(priceLabel);

        productPanel.add(Box.createVerticalStrut(10));

        JLabel descLabel = new JLabel(
                "<html><body style='width: 300px; color: #555555;'>" + product.getDescription() + "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        productPanel.add(descLabel);

        productPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(productPanel, BorderLayout.NORTH);

        // Customization Form Panel
        JPanel customPanel = new JPanel(new GridBagLayout());
        customPanel.setBackground(new Color(255, 250, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Factory to create styled styled ComboBoxes
        Font comboFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color comboBg = Color.WHITE;

        // Beans
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel beansLbl = new JLabel("Coffee Beans:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(beansLbl);
        customPanel.add(beansLbl, gbc);
        beansCombo = new JComboBox<>(new String[] { "Arabica", "Robusta", "Liberica", "Excelsa" });
        beansCombo.setFont(comboFont);
        beansCombo.setBackground(comboBg);
        gbc.gridx = 1;
        customPanel.add(beansCombo, gbc);

        // Milk
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel milkLbl = new JLabel("Milk Type:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(milkLbl);
        customPanel.add(milkLbl, gbc);
        milkCombo = new JComboBox<>(new String[] { "Full Cream", "Low Fat", "Almond", "Soy", "Oat" });
        milkCombo.setFont(comboFont);
        milkCombo.setBackground(comboBg);
        gbc.gridx = 1;
        customPanel.add(milkCombo, gbc);

        // Sugar
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel sugarLbl = new JLabel("Sugar Level:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(sugarLbl);
        customPanel.add(sugarLbl, gbc);
        sugarCombo = new JComboBox<>(new String[] { "No Sugar", "Low", "Medium", "High" });
        sugarCombo.setFont(comboFont);
        sugarCombo.setBackground(comboBg);
        sugarCombo.setSelectedIndex(2);
        gbc.gridx = 1;
        customPanel.add(sugarCombo, gbc);

        // Cream
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel creamLbl = new JLabel("Extra Cream:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(creamLbl);
        customPanel.add(creamLbl, gbc);
        creamCombo = new JComboBox<>(new String[] { "No", "Yes", "Double" });
        creamCombo.setFont(comboFont);
        creamCombo.setBackground(comboBg);
        gbc.gridx = 1;
        customPanel.add(creamCombo, gbc);

        // Toppings
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel toppingLbl = new JLabel("Toppings:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(toppingLbl);
        customPanel.add(toppingLbl, gbc);
        toppingsCombo = new JComboBox<>(
                new String[] { "None", "Chocolate Sauce", "Caramel Sauce", "Whipped Cream", "Cinnamon" });
        toppingsCombo.setFont(comboFont);
        toppingsCombo.setBackground(comboBg);
        gbc.gridx = 1;
        customPanel.add(toppingsCombo, gbc);

        // Size
        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel sizeLbl = new JLabel("Cup Size:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(sizeLbl);
        customPanel.add(sizeLbl, gbc);
        sizeCombo = new JComboBox<>(new String[] { "Small (8oz)", "Medium (12oz)", "Large (16oz)" });
        sizeCombo.setFont(comboFont);
        sizeCombo.setBackground(comboBg);
        sizeCombo.setSelectedIndex(1);
        gbc.gridx = 1;
        customPanel.add(sizeCombo, gbc);

        // Quantity
        gbc.gridx = 0;
        gbc.gridy = 6;
        JLabel qtyLbl = new JLabel("Quantity:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(qtyLbl);
        customPanel.add(qtyLbl, gbc);
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        quantitySpinner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 1;
        customPanel.add(quantitySpinner, gbc);

        mainPanel.add(customPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        buttonPanel.setBackground(new Color(255, 250, 240));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton cancelBtn = new JButton("Cancel");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(cancelBtn);
        // Maybe make Cancel less prominent?
        cancelBtn.setBackground(new Color(220, 220, 220));
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.addActionListener(e -> dispose());

        JButton addToCartBtn = new JButton("Add to Cart");
        CoffeeShopManagementSystem.util.StyleConfig.styleSuccessButton(addToCartBtn);
        addToCartBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addToCartBtn.setPreferredSize(new Dimension(140, 40));
        addToCartBtn.addActionListener(e -> {
            buildCustomization();
            confirmed = true;
            dispose();
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(addToCartBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void buildCustomization() {
        quantity = (Integer) quantitySpinner.getValue();
        customization = String.format(
                "Beans: %s | Milk: %s | Sugar: %s | Cream: %s | Toppings: %s | Size: %s",
                beansCombo.getSelectedItem(),
                milkCombo.getSelectedItem(),
                sugarCombo.getSelectedItem(),
                creamCombo.getSelectedItem(),
                toppingsCombo.getSelectedItem(),
                sizeCombo.getSelectedItem());
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCustomization() {
        return customization;
    }

    public boolean isBuyNow() {
        // This would be set based on which button was clicked
        // For simplicity, we'll check in the calling code
        return confirmed;
    }
}
