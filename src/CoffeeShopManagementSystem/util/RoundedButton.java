package CoffeeShopManagementSystem.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Custom Rounded Button with Hover Effects
 * Coffee-themed styling with smooth transitions
 */
public class RoundedButton extends JButton {
    
    private Color normalColor;
    private Color hoverColor;
    private Color currentColor;
    private int cornerRadius;
    private boolean isHovering = false;
    
    public RoundedButton(String text) {
        super(text);
        this.cornerRadius = 15;
        this.normalColor = new Color(101, 67, 33); // Dark brown
        this.hoverColor = new Color(139, 115, 85); // Lighter brown/beige
        this.currentColor = normalColor;
        
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovering = true;
                currentColor = hoverColor;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovering = false;
                currentColor = normalColor;
                repaint();
            }
        });
    }
    
    public RoundedButton(String text, Color normalColor, Color hoverColor) {
        this(text);
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.currentColor = normalColor;
    }
    
    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }
    
    public void setNormalColor(Color color) {
        this.normalColor = color;
        if (!isHovering) {
            this.currentColor = color;
            repaint();
        }
    }
    
    public void setHoverColor(Color color) {
        this.hoverColor = color;
        if (isHovering) {
            this.currentColor = color;
            repaint();
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw rounded rectangle background
        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        
        // Add glow effect on hover
        if (isHovering) {
            g2.setColor(new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 100));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius);
        }
        
        g2.dispose();
        
        super.paintComponent(g);
    }
    
    @Override
    protected void paintBorder(Graphics g) {
        // No border painting needed
    }
}

