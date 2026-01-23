package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Customer Profile Panel - User profile management
 */
public class CustomerProfilePanel extends JPanel {

    private User currentUser;
    private UserDAO userDAO;
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField genderField;
    private JLabel avatarLabel;
    private JButton saveBtn;

    public CustomerProfilePanel(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        loadProfile();
    }

    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("My Profile");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Main content panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;

        // Form fields
        gbc.gridheight = 1;
        gbc.gridx = 0; // Reset X to 0 since avatar panel is gone
        gbc.gridy = 0;
        JLabel usernameLabel = new JLabel("Username:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(usernameLabel);
        mainPanel.add(usernameLabel, gbc);
        usernameField = new JTextField(25);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(300, 35));
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel emailLabel = new JLabel("Email:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(emailLabel);
        mainPanel.add(emailLabel, gbc);
        emailField = new JTextField(25); // Assign to class member
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setPreferredSize(new Dimension(300, 35));
        emailField.setEditable(false); // Read-only
        emailField.setBackground(new Color(230, 230, 230));
        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel phoneLabel = new JLabel("Phone:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(phoneLabel);
        mainPanel.add(phoneLabel, gbc);
        phoneField = new JTextField(25); // Assign to class member
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        phoneField.setPreferredSize(new Dimension(300, 35));
        phoneField.setEditable(false); // Read-only
        phoneField.setBackground(new Color(230, 230, 230));
        gbc.gridx = 1;
        mainPanel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel genderLabel = new JLabel("Gender:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(genderLabel);
        mainPanel.add(genderLabel, gbc);
        genderField = new JTextField(25); // Assign to class member
        genderField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        genderField.setPreferredSize(new Dimension(300, 35));
        genderField.setEditable(false); // Read-only
        genderField.setBackground(new Color(230, 230, 230));
        gbc.gridx = 1;
        mainPanel.add(genderField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(245, 245, 250));

        saveBtn = new JButton("Save Changes");
        CoffeeShopManagementSystem.util.StyleConfig.styleSuccessButton(saveBtn);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveBtn.setPreferredSize(new Dimension(150, 40));
        saveBtn.addActionListener(e -> saveProfile());

        JButton cancelBtn = new JButton("Cancel");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> loadProfile());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void loadProfile() {
        // Refresh user data from database
        User updatedUser = userDAO.getUserById(currentUser.getUserId());
        if (updatedUser != null) {
            currentUser = updatedUser;
        }

        usernameField.setText(currentUser.getUsername());
        emailField.setText(currentUser.getEmail());
        phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "N/A");
        genderField.setText(currentUser.getGender() != null ? currentUser.getGender() : "N/A");
    }

    private void saveProfile() {
        String username = usernameField.getText().trim();

        // Validation
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username is required!",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Username must be at least 3 characters long!",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check if username already exists (if changed)
        if (!username.equals(currentUser.getUsername())) {
            if (userDAO.usernameExists(username)) {
                JOptionPane.showMessageDialog(this,
                        "Username already exists!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Update user
        currentUser.setUsername(username);
        // Note: Other fields (Email, Phone, Gender) are kept as they are in the
        // currentUser object
        // The DAO should ideally handle updating only modified fields or all fields
        // correctly.
        // Assuming updateUser updates all fields from the object, so we must ensure
        // other fields in currentUser are still valid/preserved.
        // Since we refresh currentUser in loadProfile, they should be present.

        if (userDAO.updateUser(currentUser)) {
            JOptionPane.showMessageDialog(this,
                    "Profile updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            loadProfile();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update profile!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshProfile() {
        loadProfile();
    }
}
