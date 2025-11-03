package CustomerFeedback.app;

import CustomerFeedback.dao.*;
import CustomerFeedback.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Scanner;

public class MainApp {

    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

    public static void main(String[] args) {
        System.out.println("=== Customer Feedback System ===");
        Scanner sc = new Scanner(System.in);

        ProductDAO productDAO = new ProductDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        FeedbackDAO feedbackDAO = new FeedbackDAO();
        ReplyDAO replyDAO = new ReplyDAO();

        // Step 1: Ensure products exist
        List<Product> products = productDAO.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("Initializing sample products...");
            productDAO.addProduct(new Product("Laptop", "Electronics"));
            productDAO.addProduct(new Product("Smartphone", "Electronics"));
            productDAO.addProduct(new Product("Headphones", "Accessories"));
            productDAO.addProduct(new Product("Washing Machine", "Appliances"));
            productDAO.addProduct(new Product("Microwave", "Appliances"));
            productDAO.addProduct(new Product("Refrigerator", "Appliances"));
            productDAO.addProduct(new Product("TV", "Electronics"));
            productDAO.addProduct(new Product("Camera", "Electronics"));
            productDAO.addProduct(new Product("Smartwatch", "Electronics"));
            productDAO.addProduct(new Product("Printer", "Office"));
            System.out.println("Products added successfully!\n");
        }

        // Step 2: Customer login/register
        System.out.print("Are you an existing customer? (yes/no): ");
        String response = sc.nextLine().trim().toLowerCase();

        Customer customer = null;

        if (response.equals("yes")) {
            System.out.print("Enter your Customer_ID: ");
            int id = sc.nextInt();
            customer = customerDAO.getCustomerById(id);

            if (customer == null) {
                System.out.println("No customer found with that email. Please register as new customer.");
                customer = registerNewCustomer(sc, customerDAO);
            } else {
                System.out.println("Welcome back, " + customer.getName() + "!");
            }
        } else {
            customer = registerNewCustomer(sc, customerDAO);
        }

        // Step 3: Menu for operations
        int choice;
        do {
            System.out.println("\n=== MENU ===");
            System.out.println("1. Give New Feedback");
            System.out.println("2. View My Feedbacks");
            System.out.println("3. Update My Details");
            System.out.println("4. View All Customers");
            System.out.println("5. View All Products");
            System.out.println("6. View All Feedbacks");
            System.out.println("7. View All Replies");
            System.out.println("8. Get Customer by ID");
            System.out.println("9. Get Product by ID");
            System.out.println("10. Get Feedback by ID");
            System.out.println("11. Get Reply by ID");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> giveFeedback(sc, customer, productDAO, feedbackDAO, replyDAO);
                case 2 -> {
                    List<Feedback> feedbacks = feedbackDAO.getFeedbacksByCustomerId(customer.getCustomerId());

                    if (feedbacks == null || feedbacks.isEmpty()) {
                        System.out.println("No feedbacks found for customer: " + customer.getName());
                    } else {
                        System.out.println("\n=== Your Feedback History ===");
                        feedbacks.forEach(System.out::println);
                    }
                }

                case 3 -> updateCustomerDetails(sc, customer, customerDAO);
                case 4 -> customerDAO.getAllCustomers().forEach(System.out::println);
                case 5 -> productDAO.getAllProducts().forEach(System.out::println);
                case 6 -> feedbackDAO.getAllFeedbacks().forEach(System.out::println);
                case 7 -> replyDAO.getAllReplies().forEach(System.out::println);

                case 8 -> {
                    System.out.print("Enter Customer ID: ");
                    int cid = sc.nextInt();
                    sc.nextLine();
                    Customer c = customerDAO.getCustomerById(cid);
                    System.out.println(c != null ? c : "Customer not found!");
                }
                case 9 -> {
                    System.out.print("Enter Product ID: ");
                    int pid = sc.nextInt();
                    sc.nextLine();
                    Product p = productDAO.getProductById(pid);
                    System.out.println(p != null ? p : "Product not found!");
                }
                case 10 -> {
                    System.out.print("Enter Feedback ID: ");
                    int fid = sc.nextInt();
                    sc.nextLine();
                    Feedback f = feedbackDAO.getFeedbackById(fid);
                    System.out.println(f != null ? f : "Feedback not found!");
                }
                case 11 -> {
                    System.out.print("Enter Feedback ID: ");
                    int fid = sc.nextInt();
                    sc.nextLine();
                    List<Reply> replies = replyDAO.getRepliesByFeedbackId(fid);
                    if (replies.isEmpty()) {
                        System.out.println("No replies found for feedback ID: " + fid);
                    } else {
                        replies.forEach(System.out::println);
                    }

                }
                case 0 -> System.out.println("Exiting... Goodbye!");
                default -> System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);

        DBConnection.closeConnection();
    }

    // Register new customer helper
    private static Customer registerNewCustomer(Scanner sc, CustomerDAO customerDAO) {
        System.out.println("\n=== Register New Customer ===");
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter your email: ");
        String email = sc.nextLine();
        System.out.print("Enter your phone: ");
        String phone = sc.nextLine();

        Customer customer = new Customer(name, email, phone);
        customerDAO.addCustomer(customer);
        System.out.println("Registration successful!");
        return customerDAO.getCustomerByEmail(email);
    }

    // Give feedback helper
    private static void giveFeedback(Scanner sc, Customer customer,
                                     ProductDAO productDAO, FeedbackDAO feedbackDAO, ReplyDAO replyDAO) {
        System.out.println("\nAvailable Products:");
        productDAO.getAllProducts().forEach(p ->
                System.out.println(p.getProductId() + " - " + p.getName() + " (" + p.getCategory() + ")"));

        System.out.print("\nEnter Product ID to give feedback: ");
        int productId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter your feedback: ");
        String comment = sc.nextLine();
        System.out.print("Rate the product (1-5): ");
        int rating = sc.nextInt();
        sc.nextLine();

        Feedback feedback = new Feedback();
        feedback.setCustomerId(customer.getCustomerId());
        feedback.setProductId(productId);
        feedback.setComment(comment);
        feedback.setRating(rating);
        feedback.setStatus("NEW");
        feedbackDAO.addFeedback(feedback);

        Reply reply = new Reply();
        reply.setFeedbackId(feedback.getFeedbackId());
        reply.setAdminName("System");
        reply.setMessage("Thank you for your feedback! Our team will review it soon.");
        replyDAO.addReply(reply);

        System.out.println("Feedback submitted successfully!");
    }

    // Update customer details helper
    private static void updateCustomerDetails(Scanner sc, Customer customer, CustomerDAO customerDAO) {
        System.out.println("\n=== Update Your Details ===");
        System.out.print("Enter new name (current: " + customer.getName() + "): ");
        String newName = sc.nextLine();
        System.out.print("Enter new phone (current: " + customer.getPhone() + "): ");
        String newPhone = sc.nextLine();

        if (!newName.isEmpty()) customer.setName(newName);
        if (!newPhone.isEmpty()) customer.setPhone(newPhone);

        customerDAO.updateCustomer(customer);
        System.out.println("Details updated successfully!");
    }
}
