package dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @NotNull(message = "Order ID is required.")
    @Positive(message = "Order ID must be positive.")
    private Integer orderId;


    @NotBlank(message = "Product ID is required.")
    @Size(
            max = 100,
            message = "Product ID is too long."
    )
    private String productId;


    @NotNull(message = "Rating is required.")
    @Min(
            value = 1,
            message = "Rating must be at least 1."
    )
    @Max(
            value = 5,
            message = "Rating cannot be greater than 5."
    )
    private Integer rating;


    @NotBlank(message = "Review comment is required.")
    @Size(
            min = 3,
            max = 1000,
            message = "Review comment must be between 3 and 1000 characters."
    )
    private String comment;


    public ReviewRequest() {
    }


    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }


    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }


    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }


    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}