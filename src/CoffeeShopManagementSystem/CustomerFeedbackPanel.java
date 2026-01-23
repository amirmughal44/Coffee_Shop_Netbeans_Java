package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Customer Feedback Panel
 */
public class CustomerFeedbackPanel extends JPanel {

    private User currentUser;
    private FeedbackDAO feedbackDAO;
    private JTextArea feedbackArea;
    private JTable feedbackTable;
    private DefaultTableModel feedbackModel;

    public CustomerFeedbackPanel(User user) {
        this.currentUser = user;
        this.feedbackDAO = new FeedbackDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        refreshFeedback();
    }

    private void createUI() {
        // Main Container Styling
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 40));

        // Title Section
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("Help & Feedback");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Content Grid
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        mainPanel.setBackground(new Color(245, 245, 250));

        // --- Left Column: Feedback Form ---
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)));

        // Info Header
        JLabel formHeader = new JLabel("Send us your feedback");
        formHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        formHeader.setForeground(new Color(101, 67, 33));
        formHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel formSub = new JLabel(
                "<html>We value your opinion. Please let us know if you have any suggestions or issues.</html>");
        formSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formSub.setForeground(Color.GRAY);
        formSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Text Area
        feedbackArea = new JTextArea();
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JScrollPane areaScroll = new JScrollPane(feedbackArea);
        areaScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        areaScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // Button
        JButton submitButton = new JButton("Submit Feedback");
        CoffeeShopManagementSystem.util.StyleConfig.styleSuccessButton(submitButton);
        submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.addActionListener(e -> submitFeedback());

        // Add to Form Card
        formCard.add(formHeader);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formSub);
        formCard.add(Box.createVerticalStrut(20));
        formCard.add(areaScroll);
        formCard.add(Box.createVerticalStrut(20));
        formCard.add(submitButton);

        // --- Right Column: History ---
        JPanel listCard = new JPanel(new BorderLayout());
        listCard.setBackground(Color.WHITE);
        listCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)));

        JLabel listHeader = new JLabel("Previous Feedback");
        listHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        listHeader.setForeground(new Color(101, 67, 33));
        listHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        String[] columns = { "On Date", "Your Message", "Reply" };
        feedbackModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        feedbackTable = new JTable(feedbackModel);
        CoffeeShopManagementSystem.util.StyleConfig.styleTable(feedbackTable);
        // Table Tweaks
        feedbackTable.setRowHeight(40);
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(200);

        listCard.add(listHeader, BorderLayout.NORTH);
        listCard.add(new JScrollPane(feedbackTable), BorderLayout.CENTER);

        // Add layouts to Main Panel
        mainPanel.add(formCard);
        mainPanel.add(listCard);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void submitFeedback() {
        String message = feedbackArea.getText().trim();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter feedback.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (feedbackDAO.submitFeedback(currentUser.getUserId(), message)) {
            JOptionPane.showMessageDialog(this, "Feedback submitted successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            feedbackArea.setText("");
            refreshFeedback();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to submit feedback.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshFeedback() {
        List<Feedback> list = feedbackDAO.getUserFeedback(currentUser.getUserId());
        feedbackModel.setRowCount(0);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");

        for (Feedback f : list) {
            String dateStr = f.getCreatedAt() != null ? sdf.format(f.getCreatedAt()) : "-";
            feedbackModel.addRow(new Object[] {
                    dateStr,
                    f.getMessage(),
                    f.getReply() != null ? f.getReply() : "Pending..."
            });
        }
    }
}
