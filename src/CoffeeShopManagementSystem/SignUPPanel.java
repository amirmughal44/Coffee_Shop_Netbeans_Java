package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.awt.*;

/**
 * Sign Up Panel for Customer registration
 * Refactored for Premium UI and Stability
 * 
 * @author Dream Brew Coffee Shop
 */
public class SignUPPanel extends JPanel {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField usernameField;
    private JPasswordField passwordField;

    private JComboBox<String> genderCombo;
    private JLabel successLabel;
    private LoginFrame parentFrame;

    public SignUPPanel(LoginFrame parent) {
        this.parentFrame = parent;

        // Logo
        ImageIcon logoIcon = ImageLoader.loadLogo(60, 60);
        JLabel logoLabel = new JLabel();
        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel contentPanel = new BackgroundContentPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 5, 20); // Reduced vertical gap
        gbc.anchor = GridBagConstraints.WEST;

        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        } else {
            logoLabel.setText("☕");
            logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        }
        logoLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        contentPanel.add(logoLabel, gbc);

        // Title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        contentPanel.add(titleLabel, gbc);

        // Reset anchor/width
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        // Inputs Helper
        int row = 2;

        // Name
        addInputRow(contentPanel, gbc, row++, "Name:", nameField = createTextField());
        // Email
        addInputRow(contentPanel, gbc, row++, "Email:", emailField = createTextField());
        // Phone
        addInputRow(contentPanel, gbc, row++, "Phone:", phoneField = createTextField());
        // Username
        addInputRow(contentPanel, gbc, row++, "Username:", usernameField = createTextField());
        // Password
        addInputRow(contentPanel, gbc, row++, "Password:", passwordField = createPasswordField());

        // Gender
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        genderLabel.setForeground(Color.WHITE);
        contentPanel.add(genderLabel, gbc);

        genderCombo = new JComboBox<>(new String[] { "Male", "Female", "Other" });
        genderCombo.setPreferredSize(new Dimension(200, 35));
        genderCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        genderCombo.setForeground(Color.BLACK); // Ensure Black Text
        genderCombo.setBackground(Color.WHITE); // Ensure White BG
        // Force opaque for combo to avoid white-on-white issues if LAF behaves oddly
        genderCombo.setOpaque(true);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        contentPanel.add(genderCombo, gbc);
        row++;

        // Success label
        successLabel = new JLabel(" ");
        successLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        contentPanel.add(successLabel, gbc);
        row++;

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton signUpButton = createStyledButton("Sign Up", new Color(101, 67, 33));
        signUpButton.addActionListener(e -> signUpAction());

        JButton clearButton = createStyledButton("Clear", new Color(139, 115, 85));
        clearButton.addActionListener(e -> clearFields());

        JButton backButton = new JButton("Back to Login");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setForeground(new Color(220, 220, 220));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> parentFrame.showSignIn());

        buttonPanel.add(signUpButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);

        gbc.gridy = row;
        contentPanel.add(buttonPanel, gbc);

        add(contentPanel, BorderLayout.CENTER);
    }

    private void addInputRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        setupField(field);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        setupField(field);
        return field;
    }

    private void setupField(JTextField field) {
        field.setPreferredSize(new Dimension(200, 35));
        field.setMinimumSize(new Dimension(150, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(Color.BLACK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(new Color(101, 67, 33));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 115, 85), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 35));
        return btn;
    }

    private void signUpAction() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String gender = (String) genderCombo.getSelectedItem();

        // 1. Validate Name
        if (name.isEmpty()) {
            showValidationError("Name cannot be empty.");
            return;
        }
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            showValidationError("Name should only contain letters and spaces.");
            return;
        }
        if (name.length() < 3 || name.length() > 50) {
            showValidationError("Name must be between 3 and 50 characters.");
            return;
        }

        // 2. Validate Email
        if (email.isEmpty()) {
            showValidationError("Email cannot be empty.");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showValidationError("Please enter a valid email address.");
            return;
        }

        // 3. Validate Phone
        if (phone.isEmpty()) {
            showValidationError("Phone number cannot be empty.");
            return;
        }
        if (!phone.matches("^03\\d{9}$")) {
            showValidationError("Phone number must start with '03' and be exactly 11 digits long.");
            return;
        }

        // 4. Validate Username
        if (username.isEmpty()) {
            showValidationError("Username cannot be empty.");
            return;
        }
        // Relaxed: Letters and Number allowed, but not strictly forced both
        if (!username.matches("^[a-zA-Z0-9]+$")) {
            showValidationError("Username must be alphanumeric (no special characters).");
            return;
        }
        if (username.length() < 3 || username.length() > 20) {
            showValidationError("Username must be between 3 and 20 characters.");
            return;
        }

        // 5. Validate Password
        if (password.isEmpty()) {
            showValidationError("Password cannot be empty.");
            return;
        }
        // Relaxed: Simple length check
        if (password.length() < 4) {
            showValidationError("Password must be at least 4 characters long.");
            return;
        }

        // 6. Validate Gender
        if (gender == null || gender.trim().isEmpty()) {
            showValidationError("Please select a gender.");
            return;
        }

        // 7. Database Validation & Creation
        try {
            if (!DatabaseConnection.testConnection()) {
                showValidationError("Database connection failed.");
                return;
            }

            UserDAO userDAO = new UserDAO();

            // Check duplicates
            if (userDAO.usernameExists(username)) {
                showValidationError("Username already exists. Please choose another.");
                return;
            }
            if (userDAO.emailExists(email)) {
                showValidationError("Email already exists. Please use another email.");
                return;
            }

            // Create User
            User user = new User(
                    username, name, email, password, gender, phone);

            if (userDAO.createUser(user)) {
                successLabel.setForeground(new Color(0, 150, 0));
                successLabel.setText("Account created successfully!");
                JOptionPane.showMessageDialog(this, "Account created successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                // Auto switch
                Timer timer = new Timer(1500, e -> parentFrame.showSignIn());
                timer.setRepeats(false);
                timer.start();
            } else {
                showValidationError("Registration failed due to a database error.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showValidationError("An unexpected error occurred: " + e.getMessage());
        }
    }

    private void showValidationError(String message) {
        successLabel.setForeground(new Color(255, 100, 100));
        successLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        genderCombo.setSelectedIndex(0);
        successLabel.setText(" ");
    }

    // Background panel
    private class BackgroundContentPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ImageIcon bgIcon = ImageLoader.loadLoginBackground(); // Using same bg for consistency or LoginPage.jpeg
            if (bgIcon != null) {
                Image bgImage = bgIcon.getImage();
                int width = getWidth();
                int height = getHeight();
                if (width > 0 && height > 0) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    // Draw image centered and covering properly?
                    // Just fill for now
                    g2d.drawImage(bgImage, 0, 0, width, height, this);

                    // Overlay
                    g2d.setColor(new Color(0, 0, 0, 150));
                    g2d.fillRect(0, 0, width, height);
                }
            } else {
                g.setColor(new Color(40, 25, 20));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}
