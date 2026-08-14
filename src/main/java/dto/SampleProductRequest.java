package dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SampleProductRequest {

    @NotNull(message = "Sample product ID is required.")
    @Positive(message = "Sample product ID must be greater than zero.")
    private Integer productId;


    @NotNull(message = "Sample product quantity is required.")
    @Positive(message = "Sample product quantity must be greater than zero.")
    private Integer quantity;


    public SampleProductRequest() {
    }


    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }


    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}