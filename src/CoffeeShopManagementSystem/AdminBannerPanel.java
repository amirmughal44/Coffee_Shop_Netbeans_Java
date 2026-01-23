package CoffeeShopManagementSystem;

import CoffeeShopManagementSystem.util.StyleConfig;
import CoffeeShopManagementSystem.util.ImageLoader;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Banner Management Panel
 */
public class AdminBannerPanel extends JPanel {
    
    private BannerDAO bannerDAO;
    private JTable bannerTable;
    private DefaultTableModel tableModel;
    
    public AdminBannerPanel() {
        this.bannerDAO = new BannerDAO();
        
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        
        createUI();
        loadBanners();
    }
    
    private void createUI() {
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 250));
        JLabel titleLabel = new JLabel("Banner Management");
        CoffeeShopManagementSystem.util.StyleConfig.styleLargeHeading(titleLabel);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Title", "Description", "Active", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bannerTable = new JTable(tableModel);
        bannerTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bannerTable.setRowHeight(40);
        bannerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        bannerTable.getTableHeader().setBackground(new Color(245, 235, 220));
        bannerTable.getTableHeader().setForeground(new Color(101, 67, 33));
        bannerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Custom renderer for actions
        bannerTable.getColumn("Actions").setCellRenderer(new BannerButtonRenderer());
        bannerTable.getColumn("Actions").setCellEditor(new BannerButtonEditor(new JCheckBox(), this));
        
        JScrollPane scrollPane = new JScrollPane(bannerTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(101, 67, 33), 1),
            "Banners",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(101, 67, 33)
        ));
        add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(245, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton addBtn = new JButton("Add Banner");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setBackground(new Color(34, 139, 34)); // Better green
        addBtn.setForeground(Color.WHITE);
        addBtn.setPreferredSize(new Dimension(150, 40));
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.addActionListener(e -> addBanner());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshBtn.setBackground(new Color(101, 67, 33)); // Coffee brown
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> loadBanners());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadBanners() {
        List<Banner> banners = bannerDAO.getAllBanners();
        tableModel.setRowCount(0);
        
        for (Banner banner : banners) {
            Object[] row = {
                banner.getBannerId(),
                banner.getTitle() != null ? banner.getTitle() : "",
                banner.getDescription() != null ? 
                    (banner.getDescription().length() > 50 ? 
                        banner.getDescription().substring(0, 50) + "..." : 
                        banner.getDescription()) : "",
                banner.isActive() ? "Yes" : "No",
                "Actions"
            };
            tableModel.addRow(row);
        }
    }
    
    private void addBanner() {
        BannerDialog dialog = new BannerDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadBanners();
        }
    }
    
    public void editBanner(int bannerId) {
        Banner banner = bannerDAO.getBannerById(bannerId);
        if (banner != null) {
            BannerDialog dialog = new BannerDialog((JFrame) SwingUtilities.getWindowAncestor(this), banner);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadBanners();
            }
        }
    }
    
    public void deleteBanner(int bannerId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this banner?",
            "Delete Banner",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (bannerDAO.deleteBanner(bannerId)) {
                JOptionPane.showMessageDialog(this, "Banner deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBanners();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete banner!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

/**
 * Banner Dialog
 */
class BannerDialog extends JDialog {
    private Banner banner;
    private JTextField titleField;
    private JTextArea descArea;
    private JTextField imagePathField;
    private JCheckBox activeCheck;
    private boolean saved = false;
    private BannerDAO bannerDAO;
    
    public BannerDialog(JFrame parent, Banner banner) {
        super(parent, banner == null ? "Add Banner" : "Edit Banner", true);
        this.banner = banner;
        this.bannerDAO = new BannerDAO();
        
        setSize(600, 400);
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
        
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel titleLabel = new JLabel("Title:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(titleLabel);
        mainPanel.add(titleLabel, gbc);
        titleField = new JTextField(30);
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleField.setPreferredSize(new Dimension(400, 35));
        if (banner != null && banner.getTitle() != null) titleField.setText(banner.getTitle());
        gbc.gridx = 1;
        mainPanel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel descLabel = new JLabel("Description:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(descLabel);
        mainPanel.add(descLabel, gbc);
        descArea = new JTextArea(5, 30);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        if (banner != null && banner.getDescription() != null) {
            descArea.setText(banner.getDescription());
        }
        gbc.gridx = 1;
        mainPanel.add(new JScrollPane(descArea), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel imagePathLabel = new JLabel("Image Path:");
        CoffeeShopManagementSystem.util.StyleConfig.styleFormLabel(imagePathLabel);
        mainPanel.add(imagePathLabel, gbc);
        imagePathField = new JTextField(30);
        imagePathField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        imagePathField.setPreferredSize(new Dimension(300, 35));
        if (banner != null && banner.getImage() != null) imagePathField.setText(banner.getImage());
        JButton browseBtn = new JButton("Browse");
        browseBtn.addActionListener(e -> browseImage());
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.add(imagePathField, BorderLayout.CENTER);
        imagePanel.add(browseBtn, BorderLayout.EAST);
        gbc.gridx = 1;
        mainPanel.add(imagePanel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        activeCheck = new JCheckBox("Active");
        activeCheck.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        if (banner != null) activeCheck.setSelected(banner.isActive());
        else activeCheck.setSelected(true);
        gbc.gridx = 1;
        mainPanel.add(activeCheck, gbc);
        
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
        saveBtn.addActionListener(e -> saveBanner());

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
    
    private void browseImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                String name = f.getName().toLowerCase();
                return f.isDirectory() || name.endsWith(".jpg") || name.endsWith(".jpeg") || 
                       name.endsWith(".png") || name.endsWith(".gif");
            }
            
            @Override
            public String getDescription() {
                return "Image Files (*.jpg, *.jpeg, *.png, *.gif)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            // Store relative path from project root
            String relativePath = "Image/" + selectedFile.getName();
            imagePathField.setText(relativePath);
        }
    }
    
    private void saveBanner() {
        String title = titleField.getText().trim();
        String description = descArea.getText().trim();
        String imagePath = imagePathField.getText().trim();
        
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Banner title is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (banner == null) {
            // Create new
            Banner newBanner = new Banner(imagePath, title, description);
            newBanner.setActive(activeCheck.isSelected());
            if (bannerDAO.createBanner(newBanner)) {
                saved = true;
                JOptionPane.showMessageDialog(this, "Banner added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add banner!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Update existing
            banner.setTitle(title);
            banner.setDescription(description);
            banner.setImage(imagePath);
            banner.setActive(activeCheck.isSelected());
            if (bannerDAO.updateBanner(banner)) {
                saved = true;
                JOptionPane.showMessageDialog(this, "Banner updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update banner!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public boolean isSaved() {
        return saved;
    }
}

/**
 * Banner Button Renderer and Editor
 */
class BannerButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public BannerButtonRenderer() {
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

class BannerButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private boolean isPushed;
    private int row;
    private AdminBannerPanel parentPanel;
    private JTable table; // Store table reference
    
    public BannerButtonEditor(JCheckBox checkBox, AdminBannerPanel panel) {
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
                int bannerId = (Integer) model.getValueAt(row, 0);
                
                String[] options = {"Edit", "Delete", "Cancel"};
                int choice = JOptionPane.showOptionDialog(
                    SwingUtilities.getWindowAncestor(table),
                    "What would you like to do?",
                    "Banner Options",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
                );
                
                if (choice == 0) {
                    parentPanel.editBanner(bannerId);
                } else if (choice == 1) {
                    parentPanel.deleteBanner(bannerId);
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

// --- Banner Model ---
class Banner {
    private int bannerId;
    private String image;
    private String title;
    private String description;
    private boolean active;
    
    public Banner() {}
    
    public Banner(String image, String title, String description) {
        this.image = image;
        this.title = title;
        this.description = description;
        this.active = true;
    }
    
    // Getters and Setters
    public int getBannerId() { return bannerId; }
    public void setBannerId(int bannerId) { this.bannerId = bannerId; }
    
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

// --- Banner DAO ---
class BannerDAO {
    
    // Create banner
    public boolean createBanner(Banner banner) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "INSERT INTO banners (image, title, description, active) VALUES (?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, banner.getImage());
            pstmt.setString(2, banner.getTitle());
            pstmt.setString(3, banner.getDescription());
            pstmt.setBoolean(4, banner.isActive());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    banner.setBannerId(rs.getInt(1));
                }
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error creating banner: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get all banners
    public List<Banner> getAllBanners() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Banner> banners = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return banners;
            }
            
            String sql = "SELECT * FROM banners ORDER BY banner_id DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                banners.add(mapResultSetToBanner(rs));
            }
            
            return banners;
        } catch (SQLException e) {
            System.err.println("Error getting all banners: " + e.getMessage());
            e.printStackTrace();
            return banners;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get active banners only
    public List<Banner> getActiveBanners() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Banner> banners = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return banners;
            }
            
            String sql = "SELECT * FROM banners WHERE active = TRUE ORDER BY banner_id DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                banners.add(mapResultSetToBanner(rs));
            }
            
            return banners;
        } catch (SQLException e) {
            System.err.println("Error getting active banners: " + e.getMessage());
            e.printStackTrace();
            return banners;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get banner by ID
    public Banner getBannerById(int bannerId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT * FROM banners WHERE banner_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bannerId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBanner(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting banner by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update banner
    public boolean updateBanner(Banner banner) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE banners SET image = ?, title = ?, description = ?, active = ? WHERE banner_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, banner.getImage());
            pstmt.setString(2, banner.getTitle());
            pstmt.setString(3, banner.getDescription());
            pstmt.setBoolean(4, banner.isActive());
            pstmt.setInt(5, banner.getBannerId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating banner: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Delete banner
    public boolean deleteBanner(int bannerId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM banners WHERE banner_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bannerId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting banner: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Helper method to map ResultSet to Banner
    private Banner mapResultSetToBanner(ResultSet rs) throws SQLException {
        Banner banner = new Banner();
        banner.setBannerId(rs.getInt("banner_id"));
        banner.setImage(rs.getString("image"));
        banner.setTitle(rs.getString("title"));
        banner.setDescription(rs.getString("description"));
        banner.setActive(rs.getBoolean("active"));
        return banner;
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


                                                                                                                                                                                                                                                                                                                                                                                                                    