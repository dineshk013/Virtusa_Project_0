package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.exception.ResourceNotFoundException;
import CustomerFeedback.model.Feedback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackDAO.class);

    // Add new feedback + auto-generate reply
    public void addFeedback(Feedback feedback) {
        String feedbackQuery = "INSERT INTO Feedback (customer_id, product_id, rating, comment, status) VALUES (?, ?, ?, ?, ?)";
        String replyQuery = "INSERT INTO Reply (feedback_id, admin_name, message) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement feedbackStmt = conn.prepareStatement(feedbackQuery, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement replyStmt = conn.prepareStatement(replyQuery)) {

            // Insert feedback
            feedbackStmt.setInt(1, feedback.getCustomerId());
            feedbackStmt.setInt(2, feedback.getProductId());
            feedbackStmt.setInt(3, feedback.getRating());
            feedbackStmt.setString(4, feedback.getComment());
            feedbackStmt.setString(5, feedback.getStatus());
            feedbackStmt.executeUpdate();

            // Get generated feedback ID
            int feedbackId = 0;
            try (ResultSet rs = feedbackStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    feedbackId = rs.getInt(1);
                    feedback.setFeedbackId(feedbackId);
                }
            }

            // Auto-generate reply message based on rating
            String autoReply = generateAutoReply(feedback.getRating());

            // Insert auto-generated reply into Reply table
            replyStmt.setInt(1, feedbackId);
            replyStmt.setString(2, "Dinesh");
            replyStmt.setString(3, autoReply);
            replyStmt.executeUpdate();

            logger.info("Feedback added successfully for customer ID: {} with auto-reply sent", feedback.getCustomerId());
            logger.info("Reply for your feedback: {}", autoReply);


        } catch (SQLException e) {
            logger.error("Error adding feedback for customer ID: {}", feedback.getCustomerId(), e);
            throw new DatabaseException("Failed to add feedback for customer ID: " + feedback.getCustomerId(), e);
        }
    }


    // Generate system reply automatically
    private String generateAutoReply(int rating) {
        if (rating >= 4) {
            return "Thank you for your positive feedback! We're glad you liked the product.";
        } else if (rating == 3) {
            return "Thank you for your feedback! We'll work on improving our service.";
        } else {
            return "We're sorry for your experience. Our support team will contact you soon.";
        }
    }

    // Get all feedback entries
    public List<Feedback> getAllFeedbacks() {
        List<Feedback> feedbackList = new ArrayList<>();
        String query = "SELECT * FROM Feedback";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Feedback f = new Feedback();
                f.setFeedbackId(rs.getInt("feedback_id"));
                f.setCustomerId(rs.getInt("customer_id"));
                f.setProductId(rs.getInt("product_id"));
                f.setRating(rs.getInt("rating"));
                f.setComment(rs.getString("comment"));
                f.setCreatedAt(rs.getTimestamp("created_at"));
                f.setStatus(rs.getString("status"));
                feedbackList.add(f);
            }

            logger.info("Fetched {} feedback entries from the database", feedbackList.size());

        } catch (SQLException e) {
            logger.error("Error fetching feedbacks", e);
            throw new DatabaseException("Failed to fetch feedbacks", e);
        }

        return feedbackList;
    }

    // Get feedback by ID (with reply)
    public Feedback getFeedbackById(int feedbackId) {
        String query = "SELECT * FROM Feedback WHERE feedback_id = ?";
        Feedback feedback = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, feedbackId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                feedback = new Feedback();
                feedback.setFeedbackId(rs.getInt("feedback_id"));
                feedback.setCustomerId(rs.getInt("customer_id"));
                feedback.setProductId(rs.getInt("product_id"));
                feedback.setRating(rs.getInt("rating"));
                feedback.setComment(rs.getString("comment"));
                feedback.setCreatedAt(rs.getTimestamp("created_at"));
                feedback.setStatus(rs.getString("status"));
            } else {
                throw new ResourceNotFoundException("Feedback not found with ID: " + feedbackId);
            }

            logger.info("Feedback retrieved successfully for ID: {}", feedbackId);

        } catch (SQLException e) {
            logger.error("Error fetching feedback with ID {}", feedbackId, e);
            throw new DatabaseException("Failed to fetch feedback with ID: " + feedbackId, e);
        }

        return feedback;
    }

    public List<Feedback> getFeedbacksByCustomerId(int customerId) {
        String query = "SELECT * FROM Feedback WHERE customer_id = ?";
        List<Feedback> feedbackList = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setFeedbackId(rs.getInt("feedback_id"));
                feedback.setCustomerId(rs.getInt("customer_id"));
                feedback.setProductId(rs.getInt("product_id"));
                feedback.setRating(rs.getInt("rating"));
                feedback.setComment(rs.getString("comment"));
                feedback.setStatus(rs.getString("status"));
                feedback.setCreatedAt(rs.getTimestamp("created_at"));
                feedbackList.add(feedback);
            }

            if (feedbackList.isEmpty()) {
                logger.warn("No feedback found for customer ID: {}", customerId);
            } else {
                logger.info("Retrieved {} feedback(s) for customer ID: {}", feedbackList.size(), customerId);
            }

        } catch (SQLException e) {
            logger.error("Error fetching feedback for customer ID {}", customerId, e);
            throw new DatabaseException("Failed to fetch feedback for customer ID: " + customerId, e);
        }

        return feedbackList;
    }

    // Update feedback status (e.g., NEW → REPLIED)
    public void updateFeedbackStatus(int feedbackId, String newStatus) {
        String query = "UPDATE Feedback SET status = ? WHERE feedback_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, feedbackId);
            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new ResourceNotFoundException("Feedback not found with ID: " + feedbackId);
            }

            logger.info("Feedback status updated to '{}' for ID: {}", newStatus, feedbackId);

        } catch (SQLException e) {
            logger.error("Error updating feedback status for ID: {}", feedbackId, e);
            throw new DatabaseException("Failed to update feedback status for ID: " + feedbackId, e);
        }
    }
}
