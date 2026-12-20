
public class Product {

    private int productId;
    private String productName;
    private int reorderCycleDays;

    // Constructor
    public Product(int productId, String productName, int reorderCycleDays) {

        this.productId = productId;
        this.productName = productName;
        this.reorderCycleDays = reorderCycleDays;
    }

    // Getters
    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getReorderCycleDays() {
        return reorderCycleDays;
    }

    // Setters
    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setReorderCycleDays(int reorderCycleDays) {
        this.reorderCycleDays = reorderCycleDays;
    }

    @Override
    public String toString() {
        return productId + " - " + productName
                + " - " + reorderCycleDays + " days";
    }
}
