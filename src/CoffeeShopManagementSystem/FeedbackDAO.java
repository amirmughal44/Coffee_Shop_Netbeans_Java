package CoffeeShopManagementSystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Feedback
 */
public class FeedbackDAO {
    
    // Create new feedback
    public boolean submitFeedback(int userId, String message) {
        String sql = "INSERT INTO feedback (user_id, message) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, message);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Reply to feedback (Admin)
    public boolean replyToFeedback(int feedbackId, String reply) {
        String sql = "UPDATE feedback SET reply = ? WHERE feedback_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reply);
            pstmt.setInt(2, feedbackId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all feedback for Admin (with user info)
    public List<Feedback> getAllFeedback() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT f.*, u.username FROM feedback f " +
                     "JOIN users u ON f.user_id = u.user_id " +
                     "ORDER BY f.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Feedback fb = new Feedback();
                fb.setId(rs.getInt("feedback_id"));
                fb.setUserId(rs.getInt("user_id"));
                fb.setUsername(rs.getString("username"));
                fb.setMessage(rs.getString("message"));
                fb.setReply(rs.getString("reply"));
                fb.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(fb);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get feedback for a specific user
    public List<Feedback> getUserFeedback(int userId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT f.*, u.username FROM feedback f " +
                     "JOIN users u ON f.user_id = u.user_id " +
                     "WHERE f.user_id = ? " +
                     "ORDER BY f.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Feedback fb = new Feedback();
                fb.setId(rs.getInt("feedback_id"));
                fb.setUserId(rs.getInt("user_id"));
                fb.setUsername(rs.getString("username"));
                fb.setMessage(rs.getString("message"));
                fb.setReply(rs.getString("reply"));
                fb.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(fb);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
