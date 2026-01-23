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
 * Admin Category Management Panel
 */
public class AdminCategoryPanel extends JPanel {

    private CategoryDAO categoryDAO;
    private JTable categoryTable;
    private DefaultTableModel tableModel;

    public AdminCategoryPanel() {
        this.categoryDAO = new CategoryDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));

        createUI();
        loadCategories();
    }

    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("Category Management");
        StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Table
        String[] columns = { "ID", "Name", "Description", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Enable editing for Actions column
            }
        };
        categoryTable = new JTable(tableModel);
        StyleConfig.styleTable(categoryTable);
        categoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom renderer for actions
        categoryTable.getColumn("Actions").setCellRenderer(new CategoryButtonRenderer());
        categoryTable.getColumn("Actions").setCellEditor(new CategoryButtonEditor(new JCheckBox(), this));

        JScrollPane scrollPane = new JScrollPane(categoryTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Categories"));
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(245, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addBtn = new JButton("Add Category");
        StyleConfig.styleSuccessButton(addBtn);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setForeground(new Color(0, 100, 0));
        addBtn.addActionListener(e -> addCategory());

        JButton refreshBtn = new JButton("Refresh");
        StyleConfig.stylePrimaryButton(refreshBtn);
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshBtn.setForeground(new Color(101, 67, 33));
        refreshBtn.addActionListener(e -> loadCategories());

        buttonPanel.add(addBtn);
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadCategories() {
        List<Category> categories = categoryDAO.getAllCategories();
        tableModel.setRowCount(0);

        for (Category category : categories) {
            Object[] row = {
                    category.getCategoryId(),
                    category.getName(),
                    category.getDescription() != null ? (category.getDescription().length() > 50
                            ? category.getDescription().substring(0, 50) + "..."
                            : category.getDescription()) : "",
                    "Actions"
            };
            tableModel.addRow(row);
        }
    }

    private void addCategory() {
        CategoryDialog dialog = new CategoryDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadCategories();
        }
    }

    public void editCategory(int categoryId) {
        Category category = categoryDAO.getCategoryById(categoryId);
        if (category != null) {
            CategoryDialog dialog = new CategoryDialog((JFrame) SwingUtilities.getWindowAncestor(this), category);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadCategories();
            }
        }
    }

    public void deleteCategory(int categoryId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this category? Products in this category will have their category set to NULL.",
                "Delete Category",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (categoryDAO.deleteCategory(categoryId)) {
                JOptionPane.showMessageDialog(this, "Category deleted successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadCategories();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete category!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// --- Category Model ---
class Category {
    private int categoryId;
    private String name;
    private String description;
    
    public Category() {}
    
    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    // Getters and Setters
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    @Override
    public String toString() {
        return name;
    }
}

// --- Category DAO ---
class CategoryDAO {
    
    // Create category
    public boolean createCategory(Category category) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    category.setCategoryId(rs.getInt(1));
                }
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error creating category: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get all categories
    public List<Category> getAllCategories() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Category> categories = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return categories;
            }
            
            String sql = "SELECT * FROM categories ORDER BY category_id";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            
            return categories;
        } catch (SQLException e) {
            System.err.println("Error getting all categories: " + e.getMessage());
            e.printStackTrace();
            return categories;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get category by ID
    public Category getCategoryById(int categoryId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM categories WHERE category_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCategory(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting category by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update category
    public boolean updateCategory(Category category) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE categories SET name = ?, description = ? WHERE category_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            pstmt.setInt(3, category.getCategoryId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating category: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Delete category
    public boolean deleteCategory(int categoryId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM categories WHERE category_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting category: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Helper method to map ResultSet to Category
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setCategoryId(rs.getInt("category_id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        return category;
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

class CategoryDialog extends JDialog {
    private Category category;
    private JTextField nameField;
    private JTextArea descArea;
    private boolean saved = false;
    private CategoryDAO categoryDAO;

    public CategoryDialog(JFrame parent, Category category) {
        super(parent, category == null ? "Add Category" : "Edit Category", true);
        this.category = category;
        this.categoryDAO = new CategoryDAO();

        setSize(500, 300);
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

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Name:");
        StyleConfig.styleFormLabel(nameLabel);
        mainPanel.add(nameLabel, gbc);
        nameField = new JTextField();
        StyleConfig.styleTextField(nameField);
        if (category != null)
            nameField.setText(category.getName());
        gbc.gridx = 1;
        mainPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel descLabel = new JLabel("Description:");
        StyleConfig.styleFormLabel(descLabel);
        mainPanel.add(descLabel, gbc);
        descArea = new JTextArea(5, 25);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        if (category != null && category.getDescription() != null) {
            descArea.setText(category.getDescription());
        }
        gbc.gridx = 1;
        mainPanel.add(new JScrollPane(descArea), gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton("Save");
        StyleConfig.styleSuccessButton(saveBtn);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setForeground(new Color(0, 100, 0));
        saveBtn.addActionListener(e -> saveCategory());

        JButton cancelBtn = new JButton("Cancel");
        StyleConfig.stylePrimaryButton(cancelBtn);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setForeground(new Color(101, 67, 33));
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void saveCategory() {
        String name = nameField.getText().trim();
        String description = descArea.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category name is required!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (name.length() < 3) {
            JOptionPane.showMessageDialog(this, "Category name must be at least 3 characters long.", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category description is required!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (category == null) {
            // Create new
            Category newCategory = new Category(name, description);
            if (categoryDAO.createCategory(newCategory)) {
                saved = true;
                JOptionPane.showMessageDialog(this, "Category added successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add category!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Update existing
            category.setName(name);
            category.setDescription(description);
            if (categoryDAO.updateCategory(category)) {
                saved = true;
                JOptionPane.showMessageDialog(this, "Category updated successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update category!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }
}

class CategoryButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public CategoryButtonRenderer() {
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

class CategoryButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private boolean isPushed;
    private int row;
    private AdminCategoryPanel parentPanel;
    private JTable table; // Store table reference

    public CategoryButtonEditor(JCheckBox checkBox, AdminCategoryPanel panel) {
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
                int categoryId = (Integer) model.getValueAt(row, 0);

                String[] options = { "Edit", "Delete", "Cancel" };
                int choice = JOptionPane.showOptionDialog(
                        SwingUtilities.getWindowAncestor(table),
                        "What would you like to do?",
                        "Category Options",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]);

                if (choice == 0) {
                    parentPanel.editCategory(categoryId);
                } else if (choice == 1) {
                    parentPanel.deleteCategory(categoryId);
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
