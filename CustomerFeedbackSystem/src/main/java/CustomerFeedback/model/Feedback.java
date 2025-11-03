package CustomerFeedback.model;

import java.sql.Timestamp;

public class Feedback {
    private int feedbackId;
    private int customerId;
    private int productId;
    private int rating;
    private String comment;
    private Timestamp createdAt;
    private String status;

    public Feedback() {
        this.status = "NEW";
    }

    public Feedback(int feedbackId, int customerId, int productId, int rating,
                    String comment, Timestamp createdAt, String status) {
        this.feedbackId = feedbackId;
        this.customerId = customerId;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.status = status != null ? status : "NEW";
    }

    public Feedback(int customerId, int productId, int rating, String comment) {
        this.customerId = customerId;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
        this.status = "NEW";
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Feedback {" +
                "Feedback ID=" + feedbackId +
                ", Customer ID=" + customerId +
                ", Product ID=" + productId +
                ", Rating=" + rating +
                ", Comment='" + comment + '\'' +
                ", Status='" + status + '\'' +
                ", Created At=" + createdAt +
                '}';
    }
}
