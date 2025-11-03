package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.model.Feedback;
import CustomerFeedback.model.Reply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReplyDAO {

    private static final Logger logger = LoggerFactory.getLogger(ReplyDAO.class);

    // Add a reply to a feedback (admin or system)
    public void addReply(Reply reply) {
        String query = "INSERT INTO Reply(feedback_id, admin_name, message) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, reply.getFeedbackId());
            stmt.setString(2, reply.getAdminName());
            stmt.setString(3, reply.getMessage());
            stmt.executeUpdate();

            logger.info("Reply added successfully for feedback ID: {} by {}",
                    reply.getFeedbackId(), reply.getAdminName());

        } catch (SQLException e) {
            logger.error("Error adding reply for feedback ID: {}", reply.getFeedbackId(), e);
            throw new DatabaseException("Error adding reply to database.", e);
        }
    }

    // Auto-generate a system reply for a feedback
    public void addSystemReply(int feedbackId, int rating) {
        String autoReply = generateAutoReply(rating);
        Reply reply = new Reply();
        reply.setFeedbackId(feedbackId);
        reply.setAdminName("Dinesh");
        reply.setMessage(autoReply);

        addReply(reply);
    }

    // Logic for auto-generated replies
    private String generateAutoReply(int rating) {
        if (rating >= 4) {
            return "Thank you for your positive feedback! We're glad you enjoyed your purchase.";
        } else if (rating == 3) {
            return "Thank you for your honest review. We’ll work hard to improve!";
        } else {
            return "We're sorry for your experience. Our team will reach out to assist you soon.";
        }
    }

    // Fetch all replies for a specific feedback
    public List<Reply> getRepliesByFeedbackId(int feedbackId) {
        List<Reply> replies = new ArrayList<>();
        String query = "SELECT * FROM Reply WHERE feedback_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, feedbackId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Reply r = new Reply();
                r.setReplyId(rs.getInt("reply_id"));
                r.setFeedbackId(rs.getInt("feedback_id"));
                r.setAdminName(rs.getString("admin_name"));
                r.setMessage(rs.getString("message"));
                r.setRepliedAt(rs.getTimestamp("replied_at"));
                replies.add(r);
            }

            logger.info("Retrieved {} replies for feedback ID: {}", replies.size(), feedbackId);

        } catch (SQLException e) {
            logger.error("Error fetching replies for feedback ID: {}", feedbackId, e);
            throw new DatabaseException("Error fetching replies from database.", e);
        }

        return replies;
    }

    // Get all reply entries
    public List<Reply> getAllReplies() {
        List<Reply> replyList = new ArrayList<>();
        String query = "SELECT * FROM Reply";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Reply r = new Reply();
                r.setReplyId(rs.getInt("reply_id"));
                r.setFeedbackId(rs.getInt("feedback_id"));
                r.setAdminName(rs.getString("admin_name"));
                r.setMessage(rs.getString("message"));
                r.setRepliedAt(rs.getTimestamp("replied_at"));
                replyList.add(r);
            }

            logger.info("Fetched {} reply entries from the database", replyList.size());

        } catch (SQLException e) {
            logger.error("Error fetching replies", e);
            throw new DatabaseException("Failed to fetch replies", e);
        }

        return replyList;
    }
}
