package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.exception.ResourceNotFoundException;
import CustomerFeedback.model.Feedback;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FeedbackDAOTest {

    private FeedbackDAO feedbackDAO;
    private Connection mockConn;
    private PreparedStatement mockStmt;
    private PreparedStatement mockReplyStmt;
    private ResultSet mockRs;
    private MockedStatic<DBConnection> mockedDB;

    @BeforeEach
    void setup() throws Exception {
        feedbackDAO = new FeedbackDAO();
        mockConn = mock(Connection.class);
        mockStmt = mock(PreparedStatement.class);
        mockReplyStmt = mock(PreparedStatement.class);
        mockRs = mock(ResultSet.class);

        mockedDB = Mockito.mockStatic(DBConnection.class);
        mockedDB.when(DBConnection::getConnection).thenReturn(mockConn);
    }

    @AfterEach
    void tearDown() {
        mockedDB.close();
    }

    // Test addFeedback()
    @Test
    void testAddFeedback_Success() throws Exception {
        Feedback feedback = new Feedback();
        feedback.setCustomerId(1);
        feedback.setProductId(10);
        feedback.setRating(5);
        feedback.setComment("Excellent product!");
        feedback.setStatus("NEW");

        when(mockConn.prepareStatement(anyString(), anyInt())).thenReturn(mockStmt);
        when(mockConn.prepareStatement(startsWith("INSERT INTO Reply"))).thenReturn(mockReplyStmt);
        when(mockStmt.getGeneratedKeys()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt(1)).thenReturn(101);

        assertDoesNotThrow(() -> feedbackDAO.addFeedback(feedback));

        verify(mockStmt, times(1)).executeUpdate();
        verify(mockReplyStmt, times(1)).executeUpdate();
    }

    @Test
    void testAddFeedback_SQLException() throws Exception {
        Feedback feedback = new Feedback();
        feedback.setCustomerId(1);
        when(mockConn.prepareStatement(anyString(), anyInt())).thenThrow(new SQLException("DB error"));

        assertThrows(DatabaseException.class, () -> feedbackDAO.addFeedback(feedback));
    }

    // Test getFeedbackById()
    @Test
    void testGetFeedbackById_Success() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("feedback_id")).thenReturn(1);
        when(mockRs.getInt("customer_id")).thenReturn(2);
        when(mockRs.getInt("product_id")).thenReturn(3);
        when(mockRs.getInt("rating")).thenReturn(4);
        when(mockRs.getString("comment")).thenReturn("Good");
        when(mockRs.getString("status")).thenReturn("NEW");
        when(mockRs.getTimestamp("created_at")).thenReturn(new Timestamp(System.currentTimeMillis()));

        Feedback feedback = feedbackDAO.getFeedbackById(1);

        assertNotNull(feedback);
        assertEquals(1, feedback.getFeedbackId());
        assertEquals("NEW", feedback.getStatus());
    }

    @Test
    void testGetFeedbackById_NotFound() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> feedbackDAO.getFeedbackById(999));
    }

    @Test
    void testGetFeedbackById_SQLException() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("DB error"));
        assertThrows(DatabaseException.class, () -> feedbackDAO.getFeedbackById(1));
    }

    // Test getFeedbacksByCustomerId()
    @Test
    void testGetFeedbacksByCustomerId_Success() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, false); // one feedback
        when(mockRs.getInt("feedback_id")).thenReturn(1);
        when(mockRs.getInt("customer_id")).thenReturn(1);
        when(mockRs.getInt("product_id")).thenReturn(10);
        when(mockRs.getInt("rating")).thenReturn(4);
        when(mockRs.getString("comment")).thenReturn("Good product");
        when(mockRs.getString("status")).thenReturn("REPLIED");
        when(mockRs.getTimestamp("created_at")).thenReturn(new Timestamp(System.currentTimeMillis()));

        List<Feedback> feedbackList = feedbackDAO.getFeedbacksByCustomerId(1);

        assertEquals(1, feedbackList.size());
        assertEquals("REPLIED", feedbackList.get(0).getStatus());
    }

    @Test
    void testGetFeedbacksByCustomerId_SQLException() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("DB issue"));
        assertThrows(DatabaseException.class, () -> feedbackDAO.getFeedbacksByCustomerId(1));
    }

    // Test updateFeedbackStatus()
    @Test
    void testUpdateFeedbackStatus_Success() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeUpdate()).thenReturn(1);

        assertDoesNotThrow(() -> feedbackDAO.updateFeedbackStatus(1, "REPLIED"));
        verify(mockStmt, times(1)).executeUpdate();
    }

    @Test
    void testUpdateFeedbackStatus_NotFound() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeUpdate()).thenReturn(0);

        assertThrows(ResourceNotFoundException.class, () -> feedbackDAO.updateFeedbackStatus(99, "DONE"));
    }

    @Test
    void testUpdateFeedbackStatus_SQLException() throws Exception {
        when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("DB error"));
        assertThrows(DatabaseException.class, () -> feedbackDAO.updateFeedbackStatus(1, "REPLIED"));
    }
}
