package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.awt.*;

/**
 * Frame for password recovery
 * Refactored for better Layout
 * 
 * @author Dream Brew Coffee Shop
 */
public class ForgetPasswordFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField newPasswordField;


    private JPasswordField confirmPasswordField;
    private JLabel statusLabel;

    public ForgetPasswordFrame() {
        setTitle("Reset Password - Dream Brew Coffee Shop");
        setSize(550, 650); // Increased size for better visibility
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Changed to Dispose

        // Icon
        ImageIcon icon = ImageLoader.loadLogo();
        if (icon != null)
            setIconImage(icon.getImage());

        JPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 20, 8, 20);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Logo
        ImageIcon logoIcon = ImageLoader.loadLogo(80, 80);
        JLabel logoLabel = new JLabel();
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        } else {
            logoLabel.setText("☕");
            logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        }
        logoLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(logoLabel, gbc);

        // Title
        JLabel titleLabel = new JLabel("Reset Password");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        mainPanel.add(titleLabel, gbc);

        // Username
        int row = 2; // Adjusted row index starting from 2
        addInputRow(mainPanel, gbc, row++, "Username:", usernameField = createTextField());
        addInputRow(mainPanel, gbc, row++, "New Password:", newPasswordField = createPasswordField());
        addInputRow(mainPanel, gbc, row++, "Confirm Pass:", confirmPasswordField = createPasswordField());

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(statusLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0)); // Add padding

        JButton saveButton = createButton("Save", new Color(34, 139, 34)); // Green for save
        saveButton.addActionListener(e -> savePassword());

        JButton clearButton = createButton("Clear", new Color(139, 115, 85));
        clearButton.addActionListener(e -> clearFields());

        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);

        gbc.gridy = row++;
        gbc.insets = new Insets(15, 20, 15, 20); // More spacing around buttons
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void addInputRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(Color.WHITE);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void setupRadio(JRadioButton radio) {
        radio.setForeground(Color.WHITE);
        radio.setFont(new Font("Segoe UI", Font.BOLD, 14));
        radio.setOpaque(false);
        radio.setFocusPainted(false);
        radio.setContentAreaFilled(false);
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        setupField(tf);
        return tf;
    }

    private JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        setupField(pf);
        return pf;
    }

    private void setupField(JTextField field) {
        field.setPreferredSize(new Dimension(300, 45)); // Increased size
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        field.setForeground(Color.BLACK);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 115, 85), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10))); // More padding
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16)); // Larger font
        btn.setPreferredSize(new Dimension(150, 50)); // Larger button
        btn.setMinimumSize(new Dimension(150, 50));
        btn.setMaximumSize(new Dimension(150, 50));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true); // Ensure button is visible
        return btn;
    }

    private void savePassword() {
        String username = usernameField.getText().trim();
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            statusLabel.setForeground(new Color(255, 100, 100));
            statusLabel.setText("Please fill in all fields");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            statusLabel.setForeground(new Color(255, 100, 100));
            statusLabel.setText("Passwords don't match");
            return;
        }

        boolean success = false;

        // Reset Customer Password ONLY
        UserDAO userDAO = new UserDAO();
        success = userDAO.resetPassword(username, newPass);

        if (success) {
            statusLabel.setForeground(new Color(100, 255, 100));
            statusLabel.setText("Password changed successfully!");
            Timer t = new Timer(1500, e -> dispose());
            t.setRepeats(false);
            t.start();
        } else {
            statusLabel.setForeground(new Color(255, 100, 100));
            statusLabel.setText("Invalid Username");
        }
    }

    private void clearFields() {
        usernameField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
        statusLabel.setText(" ");
    }

    // Background panel for ForgotPassword
    private class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ImageIcon bgIcon = ImageLoader.loadLoginBackground();
            if (bgIcon != null) {
                Image bgImage = bgIcon.getImage();
                int width = getWidth();
                int height = getHeight();
                if (width > 0 && height > 0) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2d.drawImage(bgImage, 0, 0, width, height, this);
                    // Add semi-transparent overlay for better readability
                    g.setColor(new Color(0, 0, 0, 150)); // Darker overlay
                    g.fillRect(0, 0, width, height);
                }
            } else {
                g.setColor(new Color(40, 25, 20));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}
