package pl.edu.pk.demo.dto;

public class ProductResponse {

    private Long id;
    private String name;
    private Double price;
    private String description;

    public ProductResponse(Long id, String name, Double price, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
    public String getDescription() { return description; }
}
