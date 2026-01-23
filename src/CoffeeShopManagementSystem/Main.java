package CoffeeShopManagementSystem;

import javax.swing.*;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.*;

/**
 * Main entry point for Dream Brew Coffee Shop Management System
 * 
 * @author Dream Brew Coffee Shop
 */
public class Main {

    public static LoginFrame loginFrame;

    public static void main(String[] args) {
        // Set system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        // Test database connection before starting
        SwingUtilities.invokeLater(() -> {
            // Test database connection
            if (!DatabaseConnection.testConnection()) {
                showDatabaseErrorDialog();
                return; // Exit if database not connected
            }

            // Create splash screen with 3 second duration and callback
            SplashScreen splash = new SplashScreen(3000, () -> {
                // This callback runs when splash is finished
                loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });

            // Start the splash
            splash.start();
        });
    }

    private static void showDatabaseErrorDialog() {
        JDialog errorDialog = new JDialog((Frame) null, "Database Connection Error", true);
        errorDialog.setSize(500, 350);
        errorDialog.setLocationRelativeTo(null);
        errorDialog.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(new Color(250, 248, 245));

        // Error icon and title
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(new Color(250, 248, 245));
        JLabel errorIcon = new JLabel("⚠️");
        errorIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        headerPanel.add(errorIcon);

        JLabel titleLabel = new JLabel("Database Connection Failed!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(139, 0, 0));
        headerPanel.add(titleLabel);

        // Error message
        JTextArea messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setOpaque(false);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageArea.setForeground(new Color(101, 67, 33));
        messageArea.setText(
            "Cannot connect to MySQL database!\n\n" +
            "Please ensure:\n" +
            "1. ✓ XAMPP MySQL service is RUNNING\n" +
            "2. ✓ Database 'dream_brew_coffee' EXISTS\n" +
            "3. ✓ MySQL JDBC driver is in classpath\n" +
            "4. ✓ Import dream_brew_coffee_FINAL.sql in phpMyAdmin\n\n" +
            "Steps to fix:\n" +
            "• Open XAMPP Control Panel\n" +
            "• Start MySQL service\n" +
            "• Open phpMyAdmin (http://localhost/phpmyadmin)\n" +
            "• Import dream_brew_coffee_FINAL.sql\n" +
            "• Restart this application"
        );
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(139, 115, 85), 1));
        scrollPane.setOpaque(false);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(250, 248, 245));
        JButton exitButton = new JButton("Exit Application");
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exitButton.setBackground(new Color(139, 0, 0));
        exitButton.setForeground(Color.WHITE);
        exitButton.setBorderPainted(false);
        exitButton.setFocusPainted(false);
        exitButton.setPreferredSize(new Dimension(150, 40));
        exitButton.addActionListener(e -> System.exit(0));

        JButton retryButton = new JButton("Retry Connection");
        retryButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        retryButton.setBackground(new Color(101, 67, 33));
        retryButton.setForeground(Color.WHITE);
        retryButton.setBorderPainted(false);
        retryButton.setFocusPainted(false);
        retryButton.setPreferredSize(new Dimension(150, 40));
        retryButton.addActionListener(e -> {
            if (DatabaseConnection.testConnection()) {
                errorDialog.dispose();
                // Start application
                SplashScreen splash = new SplashScreen(3000, () -> {
                    loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                });
                splash.start();
            } else {
                JOptionPane.showMessageDialog(errorDialog,
                    "Still cannot connect. Please check the requirements above.",
                    "Connection Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(retryButton);
        buttonPanel.add(exitButton);

        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        errorDialog.add(contentPanel);
        errorDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        errorDialog.setVisible(true);
    }
}
