package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class ProductRequest {

    // =====================================================
    // PRODUCT NAME
    // =====================================================

    @NotBlank(message = "Product name is required.")
    @Size(
            min = 2,
            max = 100,
            message = "Product name must be between 2 and 100 characters."
    )
    private String name;


    // =====================================================
    // SAMPLE PACK 30g PRICE
    // =====================================================

    @NotNull(message = "30g price is required.")
    @PositiveOrZero(message = "30g price cannot be negative.")
    private Double price30g;


    // =====================================================
    // NORMAL PRODUCT PRICES
    // =====================================================

    @NotNull(message = "250g price is required.")
    @PositiveOrZero(message = "250g price cannot be negative.")
    private Double price250g;


    @NotNull(message = "500g price is required.")
    @PositiveOrZero(message = "500g price cannot be negative.")
    private Double price500g;


    @NotNull(message = "1000g price is required.")
    @PositiveOrZero(message = "1000g price cannot be negative.")
    private Double price1000g;


    // =====================================================
    // DESCRIPTION
    // =====================================================

    @Size(
            max = 1000,
            message = "Description cannot exceed 1000 characters."
    )
    private String description;


    // =====================================================
    // IMAGE URL
    // =====================================================

    @Size(
            max = 500,
            message = "Image URL cannot exceed 500 characters."
    )
    private String imageUrl;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ProductRequest() {
    }


    // =====================================================
    // NAME
    // =====================================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    // =====================================================
    // 30g PRICE
    // =====================================================

    public Double getPrice30g() {
        return price30g;
    }

    public void setPrice30g(Double price30g) {
        this.price30g = price30g;
    }


    // =====================================================
    // 250g PRICE
    // =====================================================

    public Double getPrice250g() {
        return price250g;
    }

    public void setPrice250g(Double price250g) {
        this.price250g = price250g;
    }


    // =====================================================
    // 500g PRICE
    // =====================================================

    public Double getPrice500g() {
        return price500g;
    }

    public void setPrice500g(Double price500g) {
        this.price500g = price500g;
    }


    // =====================================================
    // 1000g PRICE
    // =====================================================

    public Double getPrice1000g() {
        return price1000g;
    }

    public void setPrice1000g(Double price1000g) {
        this.price1000g = price1000g;
    }


    // =====================================================
    // DESCRIPTION
    // =====================================================

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    // =====================================================
    // IMAGE URL
    // =====================================================

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}