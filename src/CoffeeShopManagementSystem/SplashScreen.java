package CoffeeShopManagementSystem;

import javax.swing.*;
import java.awt.*;
import CoffeeShopManagementSystem.util.ImageLoader;

public class SplashScreen extends JWindow {

    private int duration;
    private Runnable onComplete;
    private Image backgroundImage;

    public SplashScreen(int duration, Runnable onComplete) {
        this.duration = duration;
        this.onComplete = onComplete;
        
        // Load background image
        ImageIcon bgIcon = ImageLoader.loadImage("coffeeback.jpg");
        if (bgIcon != null) {
            this.backgroundImage = bgIcon.getImage();
        }
        
        createUI();
    }

    private void createUI() {
        JPanel content = (JPanel) getContentPane();
        content.setBackground(new Color(101, 67, 33)); // Fallback color
        content.setLayout(new BorderLayout());

        // Setup details
        int width = 900;
        int height = 500;
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screen.width - width) / 2;
        int y = (screen.height - height) / 2;
        setBounds(x, y, width, height);

        // Content Panel with Image Background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Draw image scaled to fill
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                    
                    // Add a semi-transparent dark overlay for text readability
                    g.setColor(new Color(0, 0, 0, 100));
                    g.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    // Fallback simpler solid color
                    g.setColor(new Color(101, 67, 33));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);

        // Logo
        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = ImageLoader.loadLogo();
        if (logoIcon != null) {
            Image img = logoIcon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(img));
        } else {
            logoLabel.setText("☕");
            logoLabel.setFont(new Font("Serif", Font.BOLD, 100));
            logoLabel.setForeground(Color.WHITE);
        }
        mainPanel.add(logoLabel, gbc);

        // Title
        JLabel titleLabel = new JLabel("Dream Brew Coffee Shop");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 0, 10, 0);
        mainPanel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Premium Coffee Experience");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        subtitleLabel.setForeground(new Color(220, 220, 220));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 50, 0);
        mainPanel.add(subtitleLabel, gbc);

        content.add(mainPanel, BorderLayout.CENTER);
    }

    public void start() {
        setVisible(true);
        toFront();

        // Build worker to run in background
        Timer timer = new Timer(duration, e -> {
            dispose();
            if (onComplete != null) {
                onComplete.run();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}
