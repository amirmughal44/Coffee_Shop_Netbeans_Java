package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminFeedbackPanel extends JPanel {

    private FeedbackDAO feedbackDAO;
    private JTable feedbackTable;
    private DefaultTableModel feedbackModel;

    public AdminFeedbackPanel() {
        this.feedbackDAO = new FeedbackDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createUI();
        refreshFeedback();
    }

    private void createUI() {
        // Main Container Styling
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 40));

        // Title
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 250));

        JLabel titleLabel = new JLabel("Customer Feedback Management");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Refresh Button in header
        JButton refreshBtn = new JButton("Refresh Data");
        CoffeeShopManagementSystem.util.StyleConfig.stylePrimaryButton(refreshBtn);
        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.addActionListener(e -> refreshFeedback());
        topPanel.add(refreshBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Main Content Card
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        // Table
        String[] columns = { "ID", "User", "Message", "Reply", "Action" };
        feedbackModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Action column
            }
        };
        feedbackTable = new JTable(feedbackModel);
        CoffeeShopManagementSystem.util.StyleConfig.styleTable(feedbackTable);
        feedbackTable.setRowHeight(45); // Taller rows

        // Custom button renderer for Reply
        feedbackTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        feedbackTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), this));

        // Column widths
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(400);
        feedbackTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        feedbackTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(feedbackTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Clean look
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        add(cardPanel, BorderLayout.CENTER);
    }

    public void refreshFeedback() {
        List<Feedback> list = feedbackDAO.getAllFeedback();
        feedbackModel.setRowCount(0);
        for (Feedback f : list) {
            feedbackModel.addRow(new Object[] {
                    f.getId(),
                    f.getUsername(),
                    f.getMessage(),
                    f.getReply() != null ? f.getReply() : "Pending...",
                    "Reply"
            });
        }
    }

    public void replyToFeedback(int row) {
        int id = (int) feedbackModel.getValueAt(row, 0);
        String currentReply = (String) feedbackModel.getValueAt(row, 3);
        String message = (String) feedbackModel.getValueAt(row, 2);
        String username = (String) feedbackModel.getValueAt(row, 1);

        ReplyDialog dialog = new ReplyDialog((JFrame) SwingUtilities.getWindowAncestor(this), username, message, currentReply);
        dialog.setVisible(true);

        if (dialog.isSent()) {
            if (feedbackDAO.replyToFeedback(id, dialog.getReply())) {
                JOptionPane.showMessageDialog(this, "Reply sent successfully!");
                refreshFeedback();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to send reply.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Custom Reply Dialog
    class ReplyDialog extends JDialog {
        private JTextArea replyArea;
        private boolean sent = false;
        private String replyText;

        public ReplyDialog(JFrame parent, String username, String message, String currentReply) {
            super(parent, "Reply to Feedback", true);
            setSize(500, 400);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());

            JPanel mainPanel = new JPanel(new GridBagLayout());
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            mainPanel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            // Customer Message Section
            gbc.gridx = 0;
            gbc.gridy = 0;
            JLabel msgLabel = new JLabel("Message from " + username + ":");
            StyleConfig.styleFormLabel(msgLabel);
            mainPanel.add(msgLabel, gbc);

            gbc.gridy = 1;
            JTextArea msgArea = new JTextArea(message);
            msgArea.setLineWrap(true);
            msgArea.setWrapStyleWord(true);
            msgArea.setEditable(false);
            msgArea.setBackground(new Color(245, 245, 250));
            msgArea.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            msgArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            mainPanel.add(msgArea, gbc);

            // Reply Section
            gbc.gridy = 2;
            JLabel replyLabel = new JLabel("Your Reply:");
            StyleConfig.styleFormLabel(replyLabel);
            mainPanel.add(replyLabel, gbc);

            gbc.gridy = 3;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            replyArea = new JTextArea();
            replyArea.setLineWrap(true);
            replyArea.setWrapStyleWord(true);
            replyArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            if (!"Pending...".equals(currentReply)) {
                replyArea.setText(currentReply);
            }
            JScrollPane scrollPane = new JScrollPane(replyArea);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            mainPanel.add(scrollPane, gbc);

            add(mainPanel, BorderLayout.CENTER);

            // Buttons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

            JButton cancelBtn = new JButton("Cancel");
            StyleConfig.stylePrimaryButton(cancelBtn);
            cancelBtn.addActionListener(e -> dispose());
            
            JButton sendBtn = new JButton("Send Reply");
            StyleConfig.styleSuccessButton(sendBtn);
            sendBtn.addActionListener(e -> {
                if (replyArea.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Reply cannot be empty!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                replyText = replyArea.getText().trim();
                sent = true;
                dispose();
            });

            buttonPanel.add(cancelBtn);
            buttonPanel.add(sendBtn);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        public boolean isSent() { return sent; }
        public String getReply() { return replyText; }
    }

    // Inner loop classes for button
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Reply");
            setBackground(new Color(101, 67, 33));
            setForeground(Color.WHITE);
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private AdminFeedbackPanel panel;
        private boolean isPushed;
        private int row;

        public ButtonEditor(JCheckBox checkBox, AdminFeedbackPanel panel) {
            super(checkBox);
            this.panel = panel;
            button = new JButton("Reply");
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            button.setBackground(new Color(101, 67, 33));
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                panel.replyToFeedback(row);
            }
            isPushed = false;
            return "Reply";
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}


