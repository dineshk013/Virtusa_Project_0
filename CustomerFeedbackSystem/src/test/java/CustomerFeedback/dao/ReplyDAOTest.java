package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.model.Reply;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReplyDAOTest {

    private ReplyDAO replyDAO;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() {
        replyDAO = new ReplyDAO();
        mockConnection = mock(Connection.class);
        mockStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
    }

    // Test addReply success
    @Test
    void testAddReply_Success() throws Exception {
        Reply reply = new Reply();
        reply.setFeedbackId(1);
        reply.setAdminName("Admin");
        reply.setMessage("Thank you!");

        try (MockedStatic<DBConnection> mocked = Mockito.mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);

            assertDoesNotThrow(() -> replyDAO.addReply(reply));
            verify(mockStatement, times(1)).executeUpdate();
        }
    }

    // Test addReply failure
    @Test
    void testAddReply_Failure() throws Exception {
        Reply reply = new Reply();
        reply.setFeedbackId(1);
        reply.setAdminName("Admin");
        reply.setMessage("Thank you!");

        try (MockedStatic<DBConnection> mocked = Mockito.mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection)
                    .thenThrow(new DatabaseException("DB error"));

            DatabaseException ex = assertThrows(DatabaseException.class, () -> replyDAO.addReply(reply));
            assertEquals("DB error", ex.getMessage());
        }
    }

    // Test addSystemReply (calls addReply internally)
    @Test
    void testAddSystemReply_Success() throws Exception {
        try (MockedStatic<DBConnection> mocked = Mockito.mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);

            assertDoesNotThrow(() -> replyDAO.addSystemReply(1, 5));
            verify(mockStatement, times(1)).executeUpdate();
        }
    }

    // Test getRepliesByFeedbackId success
    @Test
    void testGetRepliesByFeedbackId_Success() throws Exception {
        try (MockedStatic<DBConnection> mocked = Mockito.mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);
            when(mockStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true).thenReturn(false);
            when(mockResultSet.getInt("reply_id")).thenReturn(1);
            when(mockResultSet.getInt("feedback_id")).thenReturn(101);
            when(mockResultSet.getString("admin_name")).thenReturn("Admin");
            when(mockResultSet.getString("message")).thenReturn("Thank you!");
            when(mockResultSet.getTimestamp("replied_at")).thenReturn(new Timestamp(System.currentTimeMillis()));

            List<Reply> replies = replyDAO.getRepliesByFeedbackId(101);
            assertEquals(1, replies.size());
            assertEquals("Admin", replies.get(0).getAdminName());
        }
    }

    // Test getRepliesByFeedbackId failure
    @Test
    void testGetRepliesByFeedbackId_Failure() {
        try (MockedStatic<DBConnection> mocked = Mockito.mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection)
                    .thenThrow(new DatabaseException("DB error"));

            DatabaseException ex = assertThrows(DatabaseException.class,
                    () -> replyDAO.getRepliesByFeedbackId(1));
            assertEquals("DB error", ex.getMessage());
        }
    }
}
