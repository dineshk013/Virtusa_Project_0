package CustomerFeedback.model;

import java.sql.Timestamp;

public class Reply {
    private int replyId;
    private int feedbackId;
    private String adminName;
    private String message;
    private Timestamp repliedAt;

    public Reply() {}

    public Reply(int replyId, int feedbackId, String adminName, String message, Timestamp repliedAt) {
        this.replyId = replyId;
        this.feedbackId = feedbackId;
        this.adminName = adminName;
        this.message = message;
        this.repliedAt = repliedAt;
    }

    public Reply(int feedbackId, String adminName, String message) {
        this.feedbackId = feedbackId;
        this.adminName = adminName;
        this.message = message;
        this.repliedAt = new Timestamp(System.currentTimeMillis());
    }

    public int getReplyId() {
        return replyId;
    }

    public void setReplyId(int replyId) {
        this.replyId = replyId;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        if (adminName == null || adminName.trim().isEmpty()) {
            throw new IllegalArgumentException("Admin name cannot be empty");
        }
        this.adminName = adminName.trim();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Reply message cannot be empty");
        }
        this.message = message.trim();
    }

    public Timestamp getRepliedAt() {
        return repliedAt;
    }

    public void setRepliedAt(Timestamp repliedAt) {
        this.repliedAt = repliedAt;
    }

    @Override
    public String toString() {
        return "Reply {" +
                "Reply ID=" + replyId +
                ", Feedback ID=" + feedbackId +
                ", Admin='" + adminName + '\'' +
                ", Message='" + message + '\'' +
                ", Replied At=" + repliedAt +
                '}';
    }
}
