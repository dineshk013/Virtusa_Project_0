package CustomerFeedback.dao;

import CustomerFeedback.app.DBConnection;
import CustomerFeedback.exception.DatabaseException;
import CustomerFeedback.exception.DuplicateEntryException;
import CustomerFeedback.exception.ResourceNotFoundException;
import CustomerFeedback.model.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    private static final Logger logger = LoggerFactory.getLogger(CustomerDAO.class);

    // Add a new customer
    public void addCustomer(Customer customer) {
        String checkQuery = "SELECT * FROM Customer WHERE email = ?";
        String insertQuery = "INSERT INTO Customer(name, email, phone) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
             PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {

            checkStmt.setString(1, customer.getEmail());
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                logger.warn("Duplicate email found: {}", customer.getEmail());
                throw new DuplicateEntryException("Email already exists: " + customer.getEmail());
            }

            insertStmt.setString(1, customer.getName());
            insertStmt.setString(2, customer.getEmail());
            insertStmt.setString(3, customer.getPhone());
            insertStmt.executeUpdate();

            logger.info("Customer added successfully: {}", customer.getName());

        } catch (SQLException e) {
            logger.error("Error adding customer to database", e);
            throw new DatabaseException("Failed to add customer", e);
        }
    }


    // Fetch a customer by ID
    public Customer getCustomerById(int id) {
        String query = "SELECT customer_id, name, email, phone FROM Customer WHERE customer_id = ?";
        Customer customer = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    customer = new Customer();
                    customer.setCustomerId(rs.getInt("customer_id"));
                    customer.setName(rs.getString("name"));
                    customer.setEmail(rs.getString("email"));
                    customer.setPhone(rs.getString("phone"));

                    logger.info("Customer retrieved successfully (ID: {}, Email: {})",
                            customer.getCustomerId(), customer.getEmail());
                } else {
                    logger.warn("No customer found with ID: {}", id);
                    throw new ResourceNotFoundException("Customer not found with ID: " + id);
                }
            }

        } catch (SQLException e) {
            logger.error("Error fetching customer with ID {}", id, e);
            throw new DatabaseException("Failed to fetch customer with ID: " + id, e);
        }

        return customer;
    }


    // Fetch customer by email
    public Customer getCustomerByEmail(String email) {
        String query = "SELECT * FROM Customer WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setEmail(rs.getString("email"));
                customer.setPhone(rs.getString("phone"));
                return customer;
            }

        } catch (SQLException e) {
            logger.error("Error fetching customer by email: {}", email, e);
            throw new DatabaseException("Failed to fetch customer by email: " + email, e);
        }
        return null;
    }


    // Fetch all customers
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String query = "SELECT * FROM Customer";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Customer c = new Customer();
                c.setCustomerId(rs.getInt("customer_id"));
                c.setName(rs.getString("name"));
                c.setEmail(rs.getString("email"));
                c.setPhone(rs.getString("phone"));
                customers.add(c);
            }

            logger.info("Fetched {} customers from database", customers.size());

        } catch (SQLException e) {
            logger.error("Error fetching all customers", e);
            throw new DatabaseException("Failed to fetch all customers", e);
        }

        return customers;
    }

    // Update existing customer details
    public void updateCustomer(Customer customer) {
        String query = "UPDATE Customer SET name = ?, email = ?, phone = ? WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());
            ps.setInt(4, customer.getCustomerId());

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                logger.info("Customer updated successfully: {}", customer.getCustomerId());
            } else {
                logger.warn("No customer found with ID: {}", customer.getCustomerId());
            }

        } catch (SQLException e) {
            logger.error("Error updating customer with ID: {}", customer.getCustomerId(), e);
            throw new DatabaseException("Failed to update customer with ID: " + customer.getCustomerId(), e);
        }
    }


    // Delete a customer by ID
    public void deleteCustomer(int id) {
        String query = "DELETE FROM Customer WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new ResourceNotFoundException("No customer found with ID: " + id);
            }

            logger.info("Customer deleted successfully with ID: {}", id);

        } catch (SQLException e) {
            logger.error("Error deleting customer with ID {}", id, e);
            throw new DatabaseException("Failed to delete customer with ID: " + id, e);
        }
    }
}
