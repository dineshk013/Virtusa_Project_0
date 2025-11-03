package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.exception.ResourceNotFoundException;
import CustomerFeedback.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProductDAO.class);

    // Add a new product
    public void addProduct(Product product) {
        String query = "INSERT INTO Product(name, category) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getCategory());
            stmt.executeUpdate();

            logger.info("Product added successfully: {}", product.getName());

        } catch (SQLException e) {
            logger.error("Error adding product: {}", product.getName(), e);
            throw new DatabaseException("Failed to add product: " + product.getName(), e);
        }
    }

    // Get all products
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM Product";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Product p = new Product();
                p.setProductId(rs.getInt("product_id"));
                p.setName(rs.getString("name"));
                p.setCategory(rs.getString("category"));
                products.add(p);
            }

            logger.info("Fetched {} products from the database", products.size());

        } catch (SQLException e) {
            logger.error("Error fetching all products", e);
            throw new DatabaseException("Failed to fetch all products", e);
        }

        return products;
    }

    // Get product by ID
    public Product getProductById(int id) {
        String query = "SELECT * FROM Product WHERE product_id = ?";
        Product product = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setCategory(rs.getString("category"));
                logger.info("Product retrieved successfully: {}", product.getName());
            } else {
                throw new ResourceNotFoundException("Product not found with ID: " + id);
            }

        } catch (SQLException e) {
            logger.error("Error fetching product with ID {}", id, e);
            throw new DatabaseException("Failed to fetch product with ID: " + id, e);
        }

        return product;
    }

    // 🔹 Delete a product by ID
    public void deleteProduct(int id) {
        String query = "DELETE FROM Product WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new ResourceNotFoundException("No product found with ID: " + id);
            }

            logger.info("Product deleted successfully with ID: {}", id);

        } catch (SQLException e) {
            logger.error("Error deleting product with ID {}", id, e);
            throw new DatabaseException("Failed to delete product with ID: " + id, e);
        }
    }
}
