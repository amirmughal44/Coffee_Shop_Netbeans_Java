package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Customer FAQ Panel - Frequently asked questions
 */
public class CustomerFAQPanel extends JPanel {

    private FAQDAO faqDAO;
    private JPanel faqPanel;
    private JTextField searchField;

    public CustomerFAQPanel() {
        this.faqDAO = new FAQDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        loadFAQs();
    }

    private void createUI() {
        // Top Container for Title and Search
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBackground(new Color(245, 245, 250));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("Frequently Asked Questions");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        topContainer.add(titlePanel);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 245, 250));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20)); // Reduced top padding

        searchField = new JTextField(30);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(400, 35));
        searchField.addActionListener(e -> searchFAQs());

        JButton searchBtn = new JButton("Search");
        searchBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchBtn.addActionListener(e -> searchFAQs());

        JButton clearBtn = new JButton("Clear");
        clearBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadFAQs();
        });

        JLabel searchLabel = new JLabel("Search FAQs:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(searchLabel);
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        topContainer.add(searchPanel);

        add(topContainer, BorderLayout.NORTH);

        // FAQ display panel
        faqPanel = new JPanel();
        faqPanel.setLayout(new BoxLayout(faqPanel, BoxLayout.Y_AXIS));
        faqPanel.setBackground(new Color(245, 245, 250));
        faqPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(faqPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
                "FAQs",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(101, 67, 33)));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadFAQs() {
        List<FAQ> faqs = faqDAO.getAllFAQs();
        displayFAQs(faqs);
    }

    private void searchFAQs() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadFAQs();
            return;
        }

        List<FAQ> results = faqDAO.searchFAQs(searchTerm);
        displayFAQs(results);
    }

    private void displayFAQs(List<FAQ> faqs) {
        faqPanel.removeAll();

        if (faqs.isEmpty()) {
            JLabel noResults = new JLabel("No FAQs found.");
            noResults.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            noResults.setAlignmentX(Component.CENTER_ALIGNMENT);
            faqPanel.add(noResults);
        } else {
            for (FAQ faq : faqs) {
                FAQCard card = new FAQCard(faq);
                faqPanel.add(card);
                faqPanel.add(Box.createVerticalStrut(15));
            }
        }

        faqPanel.revalidate();
        faqPanel.repaint();
    }

    public void refreshFAQs() {
        loadFAQs();
    }
}

/**
 * FAQ Card Component
 */
class FAQCard extends JPanel {
    private JLabel questionLabel;
    private JLabel answerLabel;
    private boolean expanded = false;

    public FAQCard(FAQ faq) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); // Changed to BoxLayout
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        // Question
        questionLabel = new JLabel("<html><b>Q: " + faq.getQuestion() + "</b></html>");
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        questionLabel.setForeground(new Color(101, 67, 33));
        questionLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        questionLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                toggleExpansion();
            }
        });

        add(questionLabel); // Added directly

        // Answer (initially hidden)
        answerLabel = new JLabel("<html><div style='margin-top:5px;'>A: " + faq.getAnswer() + "</div></html>"); // HTML
                                                                                                                // style
                                                                                                                // adjusted
        answerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        answerLabel.setForeground(new Color(80, 80, 80));
        answerLabel.setVisible(false);

        add(answerLabel); // Added directly

        // Allow natural height, limit width
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }

    private void toggleExpansion() {
        expanded = !expanded;
        answerLabel.setVisible(expanded);

        revalidate();
        repaint();

        // Update maximum size based on new preferred size
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));

        // Scroll to this card
        SwingUtilities.invokeLater(() -> {
            JScrollPane scrollPane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
            if (scrollPane != null) {
                scrollPane.revalidate(); // Revalidate scrollpane to update layout
                Rectangle bounds = getBounds();
                scrollPane.getViewport().scrollRectToVisible(bounds);
            }
        });
    }
}
