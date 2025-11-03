package CustomerFeedback.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);

    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/feedback_system";
    private static final String USER = "root";
    private static final String PASSWORD = "Mahidinesh@07";

    // Singleton Connection Instance
    private static Connection connection = null;

    // Get connection method
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                logger.info("Database connected successfully!");
            }
        } catch (SQLException e) {
            logger.error("Database connection failed: {}", e.getMessage());
        }
        return connection;
    }

    // Close connection method
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed.");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection: {}", e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Test connection
        getConnection();
        closeConnection();
    }
}
