import java.time.LocalDate;

public class Purchase {

    private int purchaseId;
    private int customerId;
    private int productId;
    private LocalDate purchaseDate;
    private LocalDate expectedFinishDate;

    public Purchase(int purchaseId, int customerId, int productId,
                    LocalDate purchaseDate, LocalDate expectedFinishDate) {

        this.purchaseId = purchaseId;
        this.customerId = customerId;
        this.productId = productId;
        this.purchaseDate = purchaseDate;
        this.expectedFinishDate = expectedFinishDate;
    }

    public int getPurchaseId() {
        return purchaseId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getProductId() {
        return productId;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public LocalDate getExpectedFinishDate() {
        return expectedFinishDate;
    }
}