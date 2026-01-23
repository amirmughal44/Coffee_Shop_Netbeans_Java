package CoffeeShopManagementSystem.util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Centralized Style Configuration for Dream Brew Coffee Shop.
 * Ensures consistent "Premium" aesthetic (Tan/Brown theme) and high contrast.
 */
public class StyleConfig {

    // Color Palette
    public static final Color COLOR_PRIMARY_TEXT = new Color(101, 67, 33);   // Dark Brown
    public static final Color COLOR_BG_LIGHT = new Color(250, 248, 245);     // Off-White/Cream
    public static final Color COLOR_ACCENT_TAN = new Color(210, 180, 140);   // Tan/Gold
    public static final Color COLOR_ACCENT_CREAM = new Color(245, 235, 220); // Light Cream
    public static final Color COLOR_SUCCESS = new Color(144, 238, 144);      // Light Green
    public static final Color COLOR_DANGER = new Color(255, 160, 122);       // Light Salmon/Red
    public static final Color COLOR_TEXT_DARK = Color.BLACK;
    public static final Color COLOR_WHITE = Color.WHITE;

    // Fonts
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 16);

    /**
     * Styles a standard primary action button (Tan BG, Dark Brown Text).
     */
    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(COLOR_ACCENT_TAN);
        btn.setForeground(COLOR_PRIMARY_TEXT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true); // Ensure border is visible for definition
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_PRIMARY_TEXT, 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add minimal hover effect (handled by components individually usually, 
        // but we can set default properties here)
    }

    /**
     * Styles a success action button (Green BG, Dark Brown/Green Text).
     */
    public static void styleSuccessButton(JButton btn) {
        stylePrimaryButton(btn);
        btn.setBackground(COLOR_SUCCESS);
        btn.setForeground(new Color(0, 100, 0)); // Darker Green text
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 100, 0), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
    }

    /**
     * Styles a danger/remove action button (Salmon BG, Dark Brown/Red Text).
     */
    public static void styleDangerButton(JButton btn) {
        stylePrimaryButton(btn);
        btn.setBackground(COLOR_DANGER);
        btn.setForeground(new Color(139, 0, 0)); // Dark Red text
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(139, 0, 0), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
    }

    /**
     * Styles a standard text input field (Larger size, padding, clear text).
     */
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_INPUT);
        field.setForeground(COLOR_TEXT_DARK);
        field.setBackground(COLOR_WHITE);
        field.setCaretColor(COLOR_PRIMARY_TEXT);
        field.setPreferredSize(new Dimension(250, 40)); // Increased height
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_ACCENT_TAN, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10) // Padding
        ));
    }

    /**
     * Styles a JTable with consistent dark brown theme.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_INPUT);
        table.setForeground(COLOR_PRIMARY_TEXT);
        table.setBackground(COLOR_WHITE);
        table.setRowHeight(30);
        table.setSelectionBackground(COLOR_ACCENT_CREAM);
        table.setSelectionForeground(COLOR_PRIMARY_TEXT);
        table.setGridColor(new Color(200, 190, 180));
        
        // Style table header - Dark brown text on light background
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(COLOR_ACCENT_CREAM);
        table.getTableHeader().setForeground(COLOR_PRIMARY_TEXT);
        table.getTableHeader().setReorderingAllowed(false);
    }

    /**
     * Styles a heading label with consistent dark brown color and size.
     */
    public static void styleHeading(JLabel label) {
        label.setFont(FONT_HEADER);
        label.setForeground(COLOR_PRIMARY_TEXT);
    }

    /**
     * Styles a large heading label (for main titles).
     */
    public static void styleLargeHeading(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(COLOR_PRIMARY_TEXT);
    }

    /**
     * Styles a form label (for field labels like "Name:", "Email:", etc.).
     */
    public static void styleFormLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(COLOR_PRIMARY_TEXT);
    }

    /**
     * Styles a section label (for smaller section headers).
     */
    public static void styleSectionLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(COLOR_PRIMARY_TEXT);
    }
}
