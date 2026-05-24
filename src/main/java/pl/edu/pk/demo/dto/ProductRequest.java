package pl.edu.pk.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductRequest {

    @NotBlank(message = "Nazwa produktu nie może być pusta")
    @Size(max = 255, message = "Nazwa produktu nie może przekraczać 255 znaków")
    private String name;

    @NotNull(message = "Cena jest wymagana")
    @Min(value = 0, message = "Cena nie może być ujemna")
    private Double price;

    @NotBlank(message = "Opis produktu nie może być pusty")
    @Size(max = 255, message = "Opis nie może przekraczać 255 znaków")
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
