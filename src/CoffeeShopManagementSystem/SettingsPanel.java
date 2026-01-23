package CoffeeShopManagementSystem;

import javax.swing.*;
import java.awt.*;

/**
 * Settings Panel for updating user information
 * 
 * @author Dream Brew Coffee Shop
 */
public class SettingsPanel extends JPanel {
    
    private String username;
    private String loginType;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JLabel statusLabel;
    
    public SettingsPanel(String username, String loginType) {
        this.username = username;
        this.loginType = loginType;
        
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createUI();
        loadUserInfo();
    }
    
    private void createUI() {
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(245, 245, 250));
        
        JLabel titleLabel = new JLabel("Settings");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        topPanel.add(titleLabel);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Main panel with tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Personal Information Tab
        JPanel personalInfoPanel = new JPanel(new GridBagLayout());
        personalInfoPanel.setBackground(new Color(250, 248, 245));
        personalInfoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
            "Update Personal Information",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(101, 67, 33)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Name:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(nameLabel);
        personalInfoPanel.add(nameLabel, gbc);
        nameField = new JTextField(25);
        nameField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        personalInfoPanel.add(nameField, gbc);
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel emailLabel = new JLabel("Email:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(emailLabel);
        personalInfoPanel.add(emailLabel, gbc);
        emailField = new JTextField(25);
        emailField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        personalInfoPanel.add(emailField, gbc);
        
        // Phone
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel phoneLabel = new JLabel("Phone:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(phoneLabel);
        personalInfoPanel.add(phoneLabel, gbc);
        phoneField = new JTextField(25);
        phoneField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        personalInfoPanel.add(phoneField, gbc);
        
        // Status label
        statusLabel = new JLabel("");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        personalInfoPanel.add(statusLabel, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(250, 248, 245));
        
        JButton updateButton = new JButton("Update Information");
        CoffeeShopManagementSystem.util.StyleConfig.styleSuccessButton(updateButton);
        updateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        updateButton.setForeground(new Color(0, 100, 0));
        updateButton.setPreferredSize(new Dimension(180, 40));
        updateButton.addActionListener(e -> updatePersonalInfo());
        
        JButton clearButton = new JButton("Clear");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(clearButton);
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clearButton.setForeground(new Color(101, 67, 33));
        clearButton.setPreferredSize(new Dimension(180, 40));
        clearButton.addActionListener(e -> {
            loadUserInfo(); // Reset to current info instead of blank
        });
        
        buttonPanel.add(updateButton);
        buttonPanel.add(clearButton);
        
        gbc.gridy = 4;
        personalInfoPanel.add(buttonPanel, gbc);
        
        // Password Change Tab
        JPanel passwordPanel = new JPanel(new GridBagLayout());
        passwordPanel.setBackground(new Color(250, 248, 245));
        passwordPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
            "Change Password",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(101, 67, 33)
        ));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(10, 20, 10, 20);
        gbc2.anchor = GridBagConstraints.WEST;
        
        // Old Password
        gbc2.gridx = 0;
        gbc2.gridy = 0;
        JLabel oldPasswordLabel = new JLabel("Old Password:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(oldPasswordLabel);
        passwordPanel.add(oldPasswordLabel, gbc2);
        oldPasswordField = new JPasswordField(25);
        oldPasswordField.setPreferredSize(new Dimension(250, 30));
        gbc2.gridx = 1;
        passwordPanel.add(oldPasswordField, gbc2);
        
        // New Password
        gbc2.gridx = 0;
        gbc2.gridy = 1;
        JLabel newPasswordLabel = new JLabel("New Password:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(newPasswordLabel);
        passwordPanel.add(newPasswordLabel, gbc2);
        newPasswordField = new JPasswordField(25);
        newPasswordField.setPreferredSize(new Dimension(250, 30));
        gbc2.gridx = 1;
        passwordPanel.add(newPasswordField, gbc2);
        
        // Confirm Password
        gbc2.gridx = 0;
        gbc2.gridy = 2;
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(confirmPasswordLabel);
        passwordPanel.add(confirmPasswordLabel, gbc2);
        confirmPasswordField = new JPasswordField(25);
        confirmPasswordField.setPreferredSize(new Dimension(250, 30));
        gbc2.gridx = 1;
        passwordPanel.add(confirmPasswordField, gbc2);
        
        // Status label for password
        JLabel passwordStatusLabel = new JLabel("");
        passwordStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc2.gridx = 0;
        gbc2.gridy = 3;
        gbc2.gridwidth = 2;
        gbc2.anchor = GridBagConstraints.CENTER;
        passwordPanel.add(passwordStatusLabel, gbc2);
        
        // Buttons
        JPanel passwordButtonPanel = new JPanel(new FlowLayout());
        passwordButtonPanel.setBackground(new Color(250, 248, 245));
        
        JButton savePasswordButton = new JButton("Change Password");
        CoffeeShopManagementSystem.util.StyleConfig.styleSuccessButton(savePasswordButton);
        savePasswordButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        savePasswordButton.setForeground(new Color(0, 100, 0));
        savePasswordButton.setPreferredSize(new Dimension(180, 40));
        savePasswordButton.addActionListener(e -> {
            String result = changePassword();
            if (result.startsWith("Success")) {
                passwordStatusLabel.setForeground(new Color(0, 150, 0));
            } else {
                passwordStatusLabel.setForeground(Color.RED);
            }
            passwordStatusLabel.setText(result);
        });
        
        JButton clearPasswordButton = new JButton("Clear");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(clearPasswordButton);
        clearPasswordButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clearPasswordButton.setForeground(new Color(101, 67, 33));
        clearPasswordButton.setPreferredSize(new Dimension(180, 40));
        clearPasswordButton.addActionListener(e -> {
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
            passwordStatusLabel.setText("");
        });
        
        passwordButtonPanel.add(savePasswordButton);
        passwordButtonPanel.add(clearPasswordButton);
        
        gbc2.gridy = 4;
        passwordPanel.add(passwordButtonPanel, gbc2);
        
        tabbedPane.addTab("Personal Information", personalInfoPanel);
        tabbedPane.addTab("Change Password", passwordPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void loadUserInfo() {
        // Customer only
        UserDAO userDAO = new UserDAO();
        User user = userDAO.getUserByUsername(username);
        if (user != null) {
            nameField.setText(user.getName());
            emailField.setText(user.getEmail());
            phoneField.setText(user.getPhone());
        }
    }
    
    private void updatePersonalInfo() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        
        // Validation
        if (name.isEmpty() || email.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Name and Email are required fields");
            return;
        }
        
        // Email validation
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please enter a valid email address");
            return;
        }
        
        // Phone validation (optional but if provided should be valid)
        if (!phone.isEmpty() && !phone.matches("^[0-9+\\-\\s()]+$")) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please enter a valid phone number");
            return;
        }
        
        boolean success = false;
        
        if ("Admin".equals(loginType)) {
             // Admin updates disabled
             return;
        } else {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserByUsername(username);
            if (user != null) {
                user.setName(name);
                user.setEmail(email);
                user.setPhone(phone);
                success = userDAO.updateUser(user);
            }
        }
        
        if (success) {
            statusLabel.setForeground(new Color(0, 150, 0));
            statusLabel.setText("Information updated successfully!");
        } else {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Update failed");
        }
    }
    
    private String changePassword() {
        String oldPass = new String(oldPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());
        
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            return "Please fill in all fields";
        }
        
        if (newPass.length() < 6) {
            return "Password must be at least 6 characters long";
        }
        
        if (!newPass.equals(confirmPass)) {
            return "Passwords don't match";
        }
        
        if (oldPass.equals(newPass)) {
            return "New password must be different from old password";
        }
        
        boolean success = false;
        
        if ("Admin".equals(loginType)) {
            // Admin updates disabled
            return "Admin password update disabled";
        } else {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.authenticateUser(username, oldPass);
            if (user != null) {
                user.setPassword(newPass);
                success = userDAO.updateUser(user);
            } else {
                return "Invalid old password";
            }
        }
        
        if (success) {
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
            return "Success: Password changed successfully!";
        } else {
            return "Failed to change password";
        }
    }
}

