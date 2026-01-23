package CoffeeShopManagementSystem;

import javax.swing.*;
import java.awt.*;

/**
 * Main login frame with Sign In and Sign Up options
 * 
 * @author Dream Brew Coffee Shop
 */
public class LoginFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private SignInPanel signInPanel;
    private SignUPPanel signUPPanel;

    public LoginFrame() {
        setTitle("Dream Brew Coffee Shop - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 650); // Increased height for better spacing
        setLocationRelativeTo(null);
        setResizable(false);

        // Icon
        ImageIcon icon = CoffeeShopManagementSystem.util.ImageLoader.loadLogo();
        if (icon != null) {
            setIconImage(icon.getImage());
        }

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create panels
        signInPanel = new SignInPanel(this);
        signUPPanel = new SignUPPanel(this);

        mainPanel.add(signInPanel, "SIGNIN");
        mainPanel.add(signUPPanel, "SIGNUP");

        add(mainPanel);

        // Show sign in panel by default
        cardLayout.show(mainPanel, "SIGNIN");
    }

    public void showSignIn() {
        cardLayout.show(mainPanel, "SIGNIN");
    }

    public void showSignUp() {
        cardLayout.show(mainPanel, "SIGNUP");
    }

    public void openDashboard(String username, String loginType) {
        this.dispose(); // Dispose to ensure clean state
        DashboardFrame dashboard = new DashboardFrame(username, loginType);
        dashboard.setVisible(true);
    }

    public void openCustomerDashboard(User user) {
        this.dispose(); // Dispose to ensure clean state
        CustomerFrame customerFrame = new CustomerFrame(user);
        customerFrame.setVisible(true);
    }
}
