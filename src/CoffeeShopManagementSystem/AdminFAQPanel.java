package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin FAQ Management Panel
 */
public class AdminFAQPanel extends JPanel {

    private FAQDAO faqDAO;
    private JTable faqTable;
    private DefaultTableModel tableModel;

    public AdminFAQPanel() {
        this.faqDAO = new FAQDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        loadFAQs();
    }

    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("FAQ Management");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Table
        String[] columns = { "ID", "Question", "Answer", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };
        faqTable = new JTable(tableModel);
        faqTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        faqTable.setRowHeight(60);
        faqTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        faqTable.getTableHeader().setBackground(new Color(245, 235, 220));
        faqTable.getTableHeader().setForeground(new Color(101, 67, 33));
        faqTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom renderer for actions
        faqTable.getColumn("Actions").setCellRenderer(new FAQButtonRenderer());
        faqTable.getColumn("Actions").setCellEditor(new FAQButtonEditor(new JCheckBox(), this));

        JScrollPane scrollPane = new JScrollPane(faqTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
            "FAQs",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(101, 67, 33)
        ));
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(245, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addBtn = new JButton("Add FAQ");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setBackground(new Color(34, 139, 34)); // Better green
        addBtn.setForeground(Color.WHITE);
        addBtn.setPreferredSize(new Dimension(150, 40));
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.addActionListener(e -> addFAQ());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshBtn.setBackground(new Color(101, 67, 33)); // Coffee brown
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> loadFAQs());

        buttonPanel.add(addBtn);
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadFAQs() {
        List<FAQ> faqs = faqDAO.getAllFAQs();
        tableModel.setRowCount(0);

        for (FAQ faq : faqs) {
            Object[] row = {
                    faq.getFaqId(),
                    faq.getQuestion().length() > 50 ? faq.getQuestion().substring(0, 50) + "..." : faq.getQuestion(),
                    faq.getAnswer().length() > 50 ? faq.getAnswer().substring(0, 50) + "..." : faq.getAnswer(),
                    "Actions"
            };
            tableModel.addRow(row);
        }
    }

    private void addFAQ() {
        FAQDialog dialog = new FAQDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadFAQs();
        }
    }

    public void editFAQ(int faqId) {
        FAQ faq = faqDAO.getFAQById(faqId);
        if (faq != null) {
            FAQDialog dialog = new FAQDialog((JFrame) SwingUtilities.getWindowAncestor(this), faq);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadFAQs();
            }
        }
    }

    public void deleteFAQ(int faqId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this FAQ?",
                "Delete FAQ",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (faqDAO.deleteFAQ(faqId)) {
                JOptionPane.showMessageDialog(this, "FAQ deleted successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadFAQs();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete FAQ!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class FAQDialog extends JDialog {
    private FAQ faq;
    private JTextArea questionArea;
    private JTextArea answerArea;
    private boolean saved = false;
    private FAQDAO faqDAO;

    public FAQDialog(JFrame parent, FAQ faq) {
        super(parent, faq == null ? "Add FAQ" : "Edit FAQ", true);
        this.faq = faq;
        this.faqDAO = new FAQDAO();

        setSize(700, 550); // Increased size for better visibility
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        createUI();
    }

    private void createUI() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.BOTH; // Fill both

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.weighty = 0;
        JLabel questionLabel = new JLabel("Question:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(questionLabel);
        mainPanel.add(questionLabel, gbc);

        questionArea = new JTextArea(4, 50); // Larger text area
        questionArea.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 115, 85), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        if (faq != null)
            questionArea.setText(faq.getQuestion());

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.3;
        JScrollPane questionScroll = new JScrollPane(questionArea);
        questionScroll.setPreferredSize(new Dimension(400, 100));
        mainPanel.add(questionScroll, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        JLabel answerLabel = new JLabel("Answer:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(answerLabel);
        mainPanel.add(answerLabel, gbc);

        answerArea = new JTextArea(8, 50); // Larger text area
        answerArea.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);
        answerArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 115, 85), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        if (faq != null)
            answerArea.setText(faq.getAnswer());

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.7;
        JScrollPane answerScroll = new JScrollPane(answerArea);
        answerScroll.setPreferredSize(new Dimension(400, 200));
        mainPanel.add(answerScroll, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(34, 139, 34)); // Better green
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setPreferredSize(new Dimension(120, 40));
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.addActionListener(e -> saveFAQ());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(139, 115, 85)); // Coffee brown
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void saveFAQ() {
        String question = questionArea.getText().trim();
        String answer = answerArea.getText().trim();

        if (question.isEmpty() || answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both question and answer are required!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (faq == null) {
            // Create new
            FAQ newFAQ = new FAQ(question, answer);
            if (faqDAO.createFAQ(newFAQ)) {
                saved = true;
                JOptionPane.showMessageDialog(this, "FAQ added successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add FAQ!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Update existing
            faq.setQuestion(question);
            faq.setAnswer(answer);
            if (faqDAO.updateFAQ(faq)) {
                saved = true;
                JOptionPane.showMessageDialog(this, "FAQ updated successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update FAQ!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }
}

class FAQButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public FAQButtonRenderer() {
        setOpaque(true);
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setPreferredSize(new Dimension(120, 30));
    }

    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        setText("Edit / Delete");
        setBackground(new Color(101, 67, 33));
        setForeground(Color.WHITE);
        setBorderPainted(false);
        setFocusPainted(false);
        return this;
    }
}

class FAQButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private boolean isPushed;
    private int row;
    private AdminFAQPanel parentPanel;
    private JTable table; // Store table reference

    public FAQButtonEditor(JCheckBox checkBox, AdminFAQPanel panel) {
        super(checkBox);
        this.parentPanel = panel;
        button = new JButton();
        button.setOpaque(true);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(120, 30));
        button.addActionListener(e -> fireEditingStopped());
    }

    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        this.table = table; // Store table reference
        this.row = row;
        button.setText("Edit / Delete");
        button.setBackground(new Color(101, 67, 33));
        button.setForeground(Color.WHITE);
        isPushed = true;
        return button;
    }

    public Object getCellEditorValue() {
        if (isPushed && table != null) {
            try {
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                int faqId = (Integer) model.getValueAt(row, 0);

                String[] options = { "Edit", "Delete", "Cancel" };
                int choice = JOptionPane.showOptionDialog(
                        SwingUtilities.getWindowAncestor(table),
                        "What would you like to do?",
                        "FAQ Options",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]);

                if (choice == 0) {
                    parentPanel.editFAQ(faqId);
                } else if (choice == 1) {
                    parentPanel.deleteFAQ(faqId);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(table),
                        "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        isPushed = false;
        return "Edit / Delete";
    }

    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }
}

// --- FAQ Model ---
class FAQ {
    private int faqId;
    private String question;
    private String answer;
    
    public FAQ() {}
    
    public FAQ(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }
    
    // Getters and Setters
    public int getFaqId() { return faqId; }
    public void setFaqId(int faqId) { this.faqId = faqId; }
    
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
}

// --- FAQ DAO ---
class FAQDAO {
    
    // Create FAQ
    public boolean createFAQ(FAQ faq) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "INSERT INTO faqs (question, answer) VALUES (?, ?)";
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, faq.getQuestion());
            pstmt.setString(2, faq.getAnswer());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    faq.setFaqId(rs.getInt(1));
                }
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error creating FAQ: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get all FAQs
    public List<FAQ> getAllFAQs() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<FAQ> faqs = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return faqs;
            }
            
            String sql = "SELECT * FROM faqs ORDER BY faq_id DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                faqs.add(mapResultSetToFAQ(rs));
            }
            
            return faqs;
        } catch (SQLException e) {
            System.err.println("Error getting all FAQs: " + e.getMessage());
            e.printStackTrace();
            return faqs;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get FAQ by ID
    public FAQ getFAQById(int faqId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM faqs WHERE faq_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, faqId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToFAQ(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting FAQ by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Search FAQs
    public List<FAQ> searchFAQs(String searchTerm) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<FAQ> faqs = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return faqs;
            }
            
            String sql = "SELECT * FROM faqs WHERE LOWER(question) LIKE ? OR LOWER(answer) LIKE ? ORDER BY faq_id DESC";
            pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchTerm.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                faqs.add(mapResultSetToFAQ(rs));
            }
            
            return faqs;
        } catch (SQLException e) {
            System.err.println("Error searching FAQs: " + e.getMessage());
            e.printStackTrace();
            return faqs;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update FAQ
    public boolean updateFAQ(FAQ faq) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE faqs SET question = ?, answer = ? WHERE faq_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, faq.getQuestion());
            pstmt.setString(2, faq.getAnswer());
            pstmt.setInt(3, faq.getFaqId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating FAQ: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Delete FAQ
    public boolean deleteFAQ(int faqId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM faqs WHERE faq_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, faqId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting FAQ: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Helper method to map ResultSet to FAQ
    private FAQ mapResultSetToFAQ(ResultSet rs) throws SQLException {
        FAQ faq = new FAQ();
        faq.setFaqId(rs.getInt("faq_id"));
        faq.setQuestion(rs.getString("question"));
        faq.setAnswer(rs.getString("answer"));
        return faq;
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

