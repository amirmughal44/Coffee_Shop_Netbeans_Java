package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Sign In Panel for Admin and Customer login
 * Refactored for Premium UI and Stability
 * 
 * @author Dream Brew Coffee Shop
 */
public class SignInPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JRadioButton adminRadio;
    private JRadioButton customerRadio;
    private JLabel wrongCredentialLabel;
    private LoginFrame parentFrame;

    private JButton signInButton;
    private JButton signUpButton;
    private JButton forgetPasswordButton;

    public static String currentUsername;
    public static String loginType;

    public SignInPanel(LoginFrame parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());
        setOpaque(false);

        // Main content panel with background
        JPanel contentPanel = new BackgroundContentPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);

        // Logo
        ImageIcon logoIcon = ImageLoader.loadLogo(100, 100);
        JLabel logoLabel = new JLabel();
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        } else {
            logoLabel.setText("☕");
            logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        }
        logoLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        contentPanel.add(logoLabel, gbc);

        // Title
        JLabel titleLabel = new JLabel("Dream Brew Coffee");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        contentPanel.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(220, 220, 220));
        gbc.gridy = 2;
        contentPanel.add(subtitleLabel, gbc);

        // START FORM

        // Login type selection
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginTypeLabel = new JLabel("Select Role:");
        loginTypeLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginTypeLabel.setForeground(Color.WHITE);
        contentPanel.add(loginTypeLabel, gbc);

        // Radio Panel
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        radioPanel.setOpaque(false); // No background
        radioPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

        ButtonGroup loginTypeGroup = new ButtonGroup();
        adminRadio = new JRadioButton("Admin", true);
        customerRadio = new JRadioButton("Customer");

        setupRadioButton(adminRadio);
        setupRadioButton(customerRadio);

        loginTypeGroup.add(adminRadio);
        loginTypeGroup.add(customerRadio);

        radioPanel.add(adminRadio);
        radioPanel.add(customerRadio);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        contentPanel.add(radioPanel, gbc);

        // RESET fill for labels
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username field
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        usernameLabel.setForeground(Color.WHITE);
        contentPanel.add(usernameLabel, gbc);

        usernameField = new JTextField();
        setupTextField(usernameField);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        contentPanel.add(usernameField, gbc);

        // Password field with Eye Button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        passwordLabel.setForeground(Color.WHITE);
        contentPanel.add(passwordLabel, gbc);

        // Panel to hold password field and eye button
        JPanel passwordPanel = new JPanel(new BorderLayout(5, 0));
        passwordPanel.setOpaque(false);
        
        passwordField = new JPasswordField();
        setupTextField(passwordField); // Sets size
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        
        JToggleButton showPasswordBtn = new JToggleButton("👁");
        showPasswordBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16)); 
        showPasswordBtn.setPreferredSize(new Dimension(50, 40));
        showPasswordBtn.setFocusPainted(false);
        showPasswordBtn.setContentAreaFilled(false);
        showPasswordBtn.setBorderPainted(false);
        showPasswordBtn.setForeground(Color.WHITE);
        showPasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        showPasswordBtn.addActionListener(e -> {
            if (showPasswordBtn.isSelected()) {
                passwordField.setEchoChar((char) 0); // Show
            } else {
                passwordField.setEchoChar('•'); // Hide
            }
        });
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        contentPanel.add(passwordPanel, gbc);

        // Wrong credential label
        wrongCredentialLabel = new JLabel(" ");
        wrongCredentialLabel.setForeground(new Color(255, 100, 100)); // Bright Red
        wrongCredentialLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 20, 5, 20);
        contentPanel.add(wrongCredentialLabel, gbc);

        // Buttons panel
        // Use FlowLayout to allow centering when items triggers visibility
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setPreferredSize(new Dimension(300, 45));

        signInButton = createStyledButton("Sign In", new Color(101, 67, 33));
        signInButton.addActionListener(e -> signInAction());

        signUpButton = createStyledButton("Sign Up", new Color(139, 115, 85));
        signUpButton.addActionListener(e -> parentFrame.showSignUp());

        buttonPanel.add(signInButton);
        buttonPanel.add(signUpButton);

        gbc.gridy = 7;
        gbc.insets = new Insets(10, 20, 10, 20);
        contentPanel.add(buttonPanel, gbc);

        // Forgot Password Link
        forgetPasswordButton = new JButton("<html><u>Forgot Password?</u></html>");
        forgetPasswordButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        forgetPasswordButton.setBorderPainted(false);
        forgetPasswordButton.setContentAreaFilled(false);
        forgetPasswordButton.setFocusPainted(false);
        forgetPasswordButton.setForeground(new Color(220, 220, 220));
        forgetPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgetPasswordButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                forgetPasswordButton.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                forgetPasswordButton.setForeground(new Color(220, 220, 220));
            }
        });
        forgetPasswordButton.addActionListener(e -> {
            ForgetPasswordFrame forgetFrame = new ForgetPasswordFrame();
            forgetFrame.setVisible(true);
        });

        gbc.gridy = 8;
        contentPanel.add(forgetPasswordButton, gbc);

        add(contentPanel, BorderLayout.CENTER);

        // Add Listeners for role toggle
        adminRadio.addItemListener(this::onRoleChanged);
        customerRadio.addItemListener(this::onRoleChanged);

        // Initialize UI state
        updateUIForRole();

        // Add enter key listener for password/user field
        passwordField.addActionListener(e -> signInAction());
        usernameField.addActionListener(e -> signInAction());
    }

    private void onRoleChanged(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            updateUIForRole();
        }
    }

    private void updateUIForRole() {
        if (adminRadio.isSelected()) {
            // Admin selected: Hide Sign Up and Forgot Password, Center Sign In
            signUpButton.setVisible(false);
            forgetPasswordButton.setVisible(false);
        } else {
            // Customer selected: Show all
            signUpButton.setVisible(true);
            forgetPasswordButton.setVisible(true);
        }
        revalidate();
        repaint();
    }

    private void setupRadioButton(JRadioButton radio) {
        radio.setOpaque(false);
        radio.setForeground(Color.WHITE);
        radio.setFont(new Font("Segoe UI", Font.BOLD, 14));
        radio.setFocusPainted(false);
        radio.setContentAreaFilled(false);
    }

    private void setupTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(200, 40));
        field.setMinimumSize(new Dimension(150, 40));
        field.setForeground(Color.BLACK); // Explicit Black text
        field.setBackground(Color.WHITE); // Explicit White BG
        field.setCaretColor(new Color(101, 67, 33));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 115, 85), 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 40)); // Fixed size for consistency
        return btn;
    }

    private void signInAction() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            wrongCredentialLabel.setText("Username cannot be empty.");
            return;
        }

        if (password.isEmpty()) {
            wrongCredentialLabel.setText("Password cannot be empty.");
            return;
        }

        // Show loading state?
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingUtilities.invokeLater(() -> {
            try {
                // Test database connection first
                if (!DatabaseConnection.testConnection()) {
                    wrongCredentialLabel.setText("Database not connected! Check MySQL.");
                    JOptionPane.showMessageDialog(this,
                            "Cannot connect to database!\n\n" +
                                    "Please ensure:\n" +
                                    "1. XAMPP MySQL is running\n" +
                                    "2. Database 'dream_brew_coffee' exists\n" +
                                    "3. MySQL JDBC driver is in classpath",
                            "Database Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                    setCursor(Cursor.getDefaultCursor());
                    return;
                }

                if (adminRadio.isSelected()) {
                    loginType = "Admin";
                    AdminDAO adminDAO = new AdminDAO();
                    Admin admin = adminDAO.authenticateAdmin(username, password);

                    if (admin != null) {
                        currentUsername = username;
                        clearFields();
                        parentFrame.openDashboard(username, loginType);
                    } else {
                        wrongCredentialLabel.setText("Invalid Admin Credentials. Default: admin/admin123");
                    }
                } else {
                    loginType = "Customer";
                    UserDAO userDAO = new UserDAO();
                    User user = userDAO.authenticateUser(username, password);

                    if (user != null) {
                        currentUsername = username;
                        clearFields();
                        parentFrame.openCustomerDashboard(user);
                    } else {
                        wrongCredentialLabel.setText("Invalid Customer Credentials. Please sign up first.");
                    }
                }
            } catch (Exception e) {
                wrongCredentialLabel.setText("Database error: " + e.getMessage());
                JOptionPane.showMessageDialog(this,
                        "Database Error: " + e.getMessage() + "\n\n" +
                                "Please ensure MySQL is running and database is properly set up.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
        });
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        wrongCredentialLabel.setText(" ");
    }

    // Background panel for SignIn
    private class BackgroundContentPanel extends JPanel {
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

                    // Gradient Overlay for readability
                    GradientPaint gp = new GradientPaint(
                            0, 0, new Color(0, 0, 0, 100),
                            0, height, new Color(0, 0, 0, 200));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, width, height);
                }
            } else {
                g.setColor(new Color(40, 25, 20)); // Fallback Dark Coffee
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}

// --- User Model ---
class User {
    private int userId;
    private String username;
    private String name;
    private String email;
    private String password;
    private String gender;
    private String phone;
    private String avatar;

    public User() {}

    public User(String username, String name, String email, String password, String gender, String phone) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.phone = phone;
    }
    
    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}

// --- User DAO ---
class UserDAO {
    
    // Create a new user
    public boolean createUser(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            // Check if username or email already exists
            if (usernameExists(user.getUsername()) || emailExists(user.getEmail())) {
                return false;
            }
            
            String sql = "INSERT INTO users (username, email, password, name, gender, phone, avatar) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getName());
            pstmt.setString(5, user.getGender());
            pstmt.setString(6, user.getPhone());
            pstmt.setString(7, user.getAvatar());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setUserId(rs.getInt(1));
                }
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Authenticate user (case-insensitive username)
    public User authenticateUser(String username, String password) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?) AND password = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get user by ID
    public User getUserById(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update user
    public boolean updateUser(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE users SET username = ?, email = ?, password = ?, name = ?, " +
                        "gender = ?, phone = ?, avatar = ? WHERE user_id = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getName());
            pstmt.setString(5, user.getGender());
            pstmt.setString(6, user.getPhone());
            pstmt.setString(7, user.getAvatar());
            pstmt.setInt(8, user.getUserId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Check if username exists
    public boolean usernameExists(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "SELECT COUNT(*) as count FROM users WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Check if email exists
    public boolean emailExists(String email) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "SELECT COUNT(*) as count FROM users WHERE email = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get user by username
    public User getUserByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting user by username: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get user by email
    public User getUserByEmail(String email) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE email = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting user by email: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // Reset password
    public boolean resetPassword(String username, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE users SET password = ? WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error resetting password: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get all users (for admin)
    public List<User> getAllUsers() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> users = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return users;
            }
            
            String sql = "SELECT * FROM users ORDER BY created_at DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
            return users;
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
            e.printStackTrace();
            return users;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Delete user by ID
    public boolean deleteUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM users WHERE user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Helper method to map ResultSet to User
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User(
            rs.getString("username"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("gender"),
            rs.getString("phone")
        );
        user.setUserId(rs.getInt("user_id"));
        user.setAvatar(rs.getString("avatar"));
        return user;
    }
    
    // Helper method to close resources
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        DatabaseConnection.closeConnection(conn);
    }
}

// --- Admin Model ---
class Admin {
    private int adminId;
    private String username;
    private String name;
    private String email;
    private String phone;
    private String password;
    public Admin(String username, String name, String email, String phone, String password) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }
    
    // Getters and Setters
    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

// --- Admin DAO ---
class AdminDAO {
    
    // Authenticate admin (case-insensitive username)
    public Admin authenticateAdmin(String username, String password) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?) AND password = ? AND role = 'Admin'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error authenticating admin: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get admin by username
    public Admin getAdminByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE username = ? AND role = 'Admin'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting admin by username: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get admin by email
    public Admin getAdminByEmail(String email) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM users WHERE email = ? AND role = 'Admin'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting admin by email: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update admin
    public boolean updateAdmin(Admin admin) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE users SET username = ?, email = ?, password = ?, name = ?, phone = ? WHERE user_id = ? AND role = 'Admin'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, admin.getUsername());
            pstmt.setString(2, admin.getEmail());
            pstmt.setString(3, admin.getPassword());
            pstmt.setString(4, admin.getName());
            pstmt.setString(5, admin.getPhone());
            pstmt.setInt(6, admin.getAdminId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating admin: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Reset password
    public boolean resetPassword(String username, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE users SET password = ? WHERE username = ? AND role = 'Admin'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error resetting admin password: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // Create admin
    public boolean createAdmin(Admin admin) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            // Check if username already exists
            String checkSql = "SELECT COUNT(*) as count FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, admin.getUsername());
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt("count") > 0) {
                checkStmt.close();
                return false;
            }
            checkStmt.close();
            
            String sql = "INSERT INTO users (username, email, password, name, phone, role) VALUES (?, ?, ?, ?, ?, 'Admin')";
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, admin.getUsername());
            pstmt.setString(2, admin.getEmail());
            pstmt.setString(3, admin.getPassword());
            pstmt.setString(4, admin.getName());
            pstmt.setString(5, admin.getPhone());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    admin.setAdminId(generatedKeys.getInt(1));
                }
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error creating admin: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Helper method to map ResultSet to Admin
    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin(
            rs.getString("username"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("password")
        );
        admin.setAdminId(rs.getInt("user_id"));
        return admin;
    }
    
    // Helper method to close resources
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        DatabaseConnection.closeConnection(conn);
    }
}

