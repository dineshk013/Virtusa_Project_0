package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.*;
import CustomerFeedback.model.Customer;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerDAOTest {

    private Connection mockConn;
    private PreparedStatement mockStmt;
    private ResultSet mockRs;
    private CustomerDAO customerDAO;

    @BeforeEach
    void setUp() {
        mockConn = mock(Connection.class);
        mockStmt = mock(PreparedStatement.class);
        mockRs = mock(ResultSet.class);
        customerDAO = new CustomerDAO();
    }

    @Test
    void testAddCustomer_Success() throws Exception {
        Customer customer = new Customer(0, "John", "john@example.com", "9999999999");

        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);

            PreparedStatement checkStmt = mock(PreparedStatement.class);
            PreparedStatement insertStmt = mock(PreparedStatement.class);
            ResultSet checkRs = mock(ResultSet.class);

            when(mockConn.prepareStatement("SELECT * FROM Customer WHERE email = ?")).thenReturn(checkStmt);
            when(mockConn.prepareStatement("INSERT INTO Customer(name, email, phone) VALUES (?, ?, ?)")).thenReturn(insertStmt);
            when(checkStmt.executeQuery()).thenReturn(checkRs);
            when(checkRs.next()).thenReturn(false);

            customerDAO.addCustomer(customer);
            verify(insertStmt, times(1)).executeUpdate();
        }
    }

    @Test
    void testAddCustomer_DuplicateEmail_ThrowsException() throws Exception {
        Customer customer = new Customer(0, "Mohan", "mo@gmail.com", "9988776655");

        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);

            PreparedStatement checkStmt = mock(PreparedStatement.class);
            ResultSet checkRs = mock(ResultSet.class);

            when(mockConn.prepareStatement(anyString())).thenReturn(checkStmt);
            when(checkStmt.executeQuery()).thenReturn(checkRs);
            when(checkRs.next()).thenReturn(true);

            assertThrows(DuplicateEntryException.class, () -> customerDAO.addCustomer(customer));
        }
    }

    @Test
    void testGetCustomerById_Success() throws Exception {
        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true);
            when(mockRs.getInt("customer_id")).thenReturn(1);
            when(mockRs.getString("name")).thenReturn("Mohan");
            when(mockRs.getString("email")).thenReturn("mo@gmail.com");
            when(mockRs.getString("phone")).thenReturn("9988776655");

            Customer customer = customerDAO.getCustomerById(1);
            assertEquals("Mohan", customer.getName());
            assertEquals("mo@gmail.com", customer.getEmail());
        }
    }

    @Test
    void testGetCustomerById_NotFound() throws Exception {
        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(false);

            assertThrows(ResourceNotFoundException.class, () -> customerDAO.getCustomerById(100));
        }
    }

    @Test
    void testGetCustomerByEmail_Success() throws Exception {
        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true);
            when(mockRs.getInt("customer_id")).thenReturn(2);
            when(mockRs.getString("name")).thenReturn("Rahul");
            when(mockRs.getString("email")).thenReturn("ra@gmail.com");
            when(mockRs.getString("phone")).thenReturn("8877665544");

            Customer customer = customerDAO.getCustomerByEmail("ra@gmail.com");
            assertEquals("Rahul", customer.getName());
        }
    }

    @Test
    void testGetCustomerByEmail_NotFound_ReturnsNull() throws Exception {
        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(false);

            Customer result = customerDAO.getCustomerByEmail("notfound@example.com");
            assertNull(result);
        }
    }

    @Test
    void testUpdateCustomer_Success() throws Exception {
        Customer customer = new Customer(1, "Mano", "mano@gmail.com", "7766554433");

        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeUpdate()).thenReturn(1);

            customerDAO.updateCustomer(customer);
            verify(mockStmt, times(1)).executeUpdate();
        }
    }

    @Test
    void testDeleteCustomer_Success() throws Exception {
        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeUpdate()).thenReturn(1);

            customerDAO.deleteCustomer(1);
            verify(mockStmt, times(1)).executeUpdate();
        }
    }

    @Test
    void testDeleteCustomer_NotFound_ThrowsException() throws Exception {
        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeUpdate()).thenReturn(0);

            assertThrows(ResourceNotFoundException.class, () -> customerDAO.deleteCustomer(99));
        }
    }

    @Test
    void testGetAllCustomers_ReturnsList() throws Exception {
        Statement mockStatement = mock(Statement.class);
        ResultSet mockRs = mock(ResultSet.class);

        try (MockedStatic<DBConnection> dbMock = Mockito.mockStatic(DBConnection.class)) {
            dbMock.when(DBConnection::getConnection).thenReturn(mockConn);
            when(mockConn.createStatement()).thenReturn(mockStatement);
            when(mockStatement.executeQuery(anyString())).thenReturn(mockRs);

            when(mockRs.next()).thenReturn(true, false);
            when(mockRs.getInt("customer_id")).thenReturn(1);
            when(mockRs.getString("name")).thenReturn("Mohan");
            when(mockRs.getString("email")).thenReturn("mo@gmail.com");
            when(mockRs.getString("phone")).thenReturn("9988776655");

            List<Customer> customers = customerDAO.getAllCustomers();
            assertEquals(1, customers.size());
            assertEquals("Mohan", customers.get(0).getName());
        }
    }
}
