package CustomerFeedback.model;

public class Product {
    private int productId;
    private String name;
    private String category;

    public Product() {}

    public Product(int productId, String name, String category) {
        this.productId = productId;
        this.name = name;
        this.category = category;
    }

    public Product(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }
        this.category = category.trim();
    }

    @Override
    public String toString() {
        return "Product {" +
                "Product ID=" + productId +
                ", Name='" + name + '\'' +
                ", Category='" + category + '\'' +
                '}';
    }
}
