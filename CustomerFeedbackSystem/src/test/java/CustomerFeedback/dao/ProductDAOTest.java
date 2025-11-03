package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.exception.ResourceNotFoundException;
import CustomerFeedback.model.Product;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductDAOTest {

    private ProductDAO productDAO;

    @BeforeEach
    void setUp() {
        productDAO = new ProductDAO();
    }

    // Test addProduct - Success
    @Test
    void testAddProduct_Success() throws Exception {
        Product product = new Product();
        product.setName("Laptop");
        product.setCategory("Electronics");

        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);

        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConn);
            productDAO.addProduct(product);
            verify(mockStmt, times(1)).executeUpdate();
        }
    }

    // Test addProduct - Failure (DB error)
    @Test
    void testAddProduct_Failure() throws Exception {
        Product product = new Product();
        product.setName("Phone");
        product.setCategory("Electronics");

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenThrow(new DatabaseException("DB error"));

            assertThrows(DatabaseException.class, () -> productDAO.addProduct(product));
        }
    }

    // Test getAllProducts - Success
    @Test
    void testGetAllProducts_Success() throws Exception {
        Connection mockConn = mock(Connection.class);
        Statement mockStmt = mock(Statement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConn.createStatement()).thenReturn(mockStmt);
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, false);
        when(mockRs.getInt("product_id")).thenReturn(1);
        when(mockRs.getString("name")).thenReturn("Mouse");
        when(mockRs.getString("category")).thenReturn("Electronics");

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConn);
            List<Product> products = productDAO.getAllProducts();

            assertEquals(1, products.size());
            assertEquals("Mouse", products.get(0).getName());
        }
    }

    // Test getAllProducts - Failure (DB error)
    @Test
    void testGetAllProducts_Failure() throws Exception {
        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenThrow(new DatabaseException("DB error"));

            assertThrows(DatabaseException.class, () -> productDAO.getAllProducts());
        }
    }

    // Test getProductById - Success
    @Test
    void testGetProductById_Success() throws Exception {
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("product_id")).thenReturn(1);
        when(mockRs.getString("name")).thenReturn("Keyboard");
        when(mockRs.getString("category")).thenReturn("Accessories");

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConn);
            Product product = productDAO.getProductById(1);

            assertEquals("Keyboard", product.getName());
        }
    }

    // Test getProductById - Not Found
    @Test
    void testGetProductById_NotFound() throws Exception {
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConn);
            assertThrows(ResourceNotFoundException.class, () -> productDAO.getProductById(99));
        }
    }

    // Test getProductById - Failure (DB error)
    @Test
    void testGetProductById_Failure() throws Exception {
        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenThrow(new DatabaseException("DB error"));

            assertThrows(DatabaseException.class, () -> productDAO.getProductById(1));
        }
    }

    // Test deleteProduct - Success
    @Test
    void testDeleteProduct_Success() throws Exception {
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);

        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeUpdate()).thenReturn(1);

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConn);
            productDAO.deleteProduct(1);
            verify(mockStmt, times(1)).executeUpdate();
        }
    }

    // Test deleteProduct - Not Found
    @Test
    void testDeleteProduct_NotFound() throws Exception {
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);

        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeUpdate()).thenReturn(0);

        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(mockConn);
            assertThrows(ResourceNotFoundException.class, () -> productDAO.deleteProduct(100));
        }
    }

    // Test deleteProduct - Failure (DB error)
    @Test
    void testDeleteProduct_Failure() throws Exception {
        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenThrow(new DatabaseException("DB error"));

            assertThrows(DatabaseException.class, () -> productDAO.deleteProduct(5));
        }
    }
}
