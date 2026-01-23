package CoffeeShopManagementSystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    // Create product
    public boolean createProduct(Product product) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "INSERT INTO products (name, description, price, quantity, category_id, image, available) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setInt(5, product.getCategoryId());
            pstmt.setString(6, product.getImage());
            pstmt.setBoolean(7, product.isAvailable());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    product.setProductId(rs.getInt(1));
                }
                
                // Set category name
                CategoryDAO categoryDAO = new CategoryDAO();
                var category = categoryDAO.getCategoryById(product.getCategoryId());
                if (category != null) {
                    product.setCategoryName(category.getName());
                }
                
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error creating product: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Get all products
    public List<Product> getAllProducts() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return products;
            }
            
            String sql = "SELECT p.*, c.name as category_name " +
                        "FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "ORDER BY p.product_id";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            
            return products;
        } catch (SQLException e) {
            System.err.println("Error getting all products: " + e.getMessage());
            e.printStackTrace();
            return products;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get available products only
    public List<Product> getAvailableProducts() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return products;
            }
            
            String sql = "SELECT p.*, c.name as category_name " +
                        "FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE p.available = TRUE " +
                        "ORDER BY p.product_id";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            
            return products;
        } catch (SQLException e) {
            System.err.println("Error getting available products: " + e.getMessage());
            e.printStackTrace();
            return products;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get products by category
    public List<Product> getProductsByCategory(int categoryId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return products;
            }
            
            String sql = "SELECT p.*, c.name as category_name " +
                        "FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE p.category_id = ? AND p.available = TRUE " +
                        "ORDER BY p.product_id";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            
            return products;
        } catch (SQLException e) {
            System.err.println("Error getting products by category: " + e.getMessage());
            e.printStackTrace();
            return products;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Get product by ID
    public Product getProductById(int productId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return null;
            }
            
            String sql = "SELECT p.*, c.name as category_name " +
                        "FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE p.product_id = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, productId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting product by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Update product
    public boolean updateProduct(Product product) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "UPDATE products SET name = ?, description = ?, price = ?, quantity = ?, " +
                        "category_id = ?, image = ?, available = ? WHERE product_id = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setInt(5, product.getCategoryId());
            pstmt.setString(6, product.getImage());
            pstmt.setBoolean(7, product.isAvailable());
            pstmt.setInt(8, product.getProductId());
            
            boolean result = pstmt.executeUpdate() > 0;
            
            if (result) {
                // Update category name
                CategoryDAO categoryDAO = new CategoryDAO();
                var category = categoryDAO.getCategoryById(product.getCategoryId());
                if (category != null) {
                    product.setCategoryName(category.getName());
                }
            }
            
            return result;
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // Update product quantity (Direct Set)
    public boolean updateProductQuantity(int productId, int newQuantity) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) return false;
            
            String sql = "UPDATE products SET quantity = ? WHERE product_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, productId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating product quantity: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Reduce Stock (Decrement)
    public boolean reduceStock(int productId, int quantityToReduce) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) return false;
            
            String sql = "UPDATE products SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantityToReduce);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantityToReduce);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error reducing stock: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Delete product
    public boolean deleteProduct(int productId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            String sql = "DELETE FROM products WHERE product_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, productId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    // Search products
    public List<Product> searchProducts(String searchTerm) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return products;
            }
            
            String sql = "SELECT p.*, c.name as category_name " +
                        "FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE p.available = TRUE AND " +
                        "(LOWER(p.name) LIKE ? OR LOWER(p.description) LIKE ?) " +
                        "ORDER BY p.product_id";
            
            pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchTerm.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            
            return products;
        } catch (SQLException e) {
            System.err.println("Error searching products: " + e.getMessage());
            e.printStackTrace();
            return products;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    // Helper method to map ResultSet to Product
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getDouble("price"));
        product.setQuantity(rs.getInt("quantity")); 
        product.setCategoryId(rs.getInt("category_id"));
        product.setImage(rs.getString("image"));
        product.setAvailable(rs.getBoolean("available"));
        product.setCategoryName(rs.getString("category_name"));
        return product;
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
