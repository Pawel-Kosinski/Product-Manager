package pl.edu.pk.demo.messaging;

public class ProductMessage {

    private String action;
    private Long productId;
    private String productName;

    public ProductMessage() {}

    public ProductMessage(String action, Long productId, String productName) {
        this.action = action;
        this.productId = productId;
        this.productName = productName;
    }

    public String getAction() { return action; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
}
