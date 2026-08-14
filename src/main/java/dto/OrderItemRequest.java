package dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrderItemRequest {

    /*
     * NORMAL PRODUCT:
     *     productId > 0
     *
     * SAMPLE PACK:
     *     productId = -1
     *
     * Sample-pack flavour information is supplied
     * through sampleProducts.
     */

    private Integer productId;


    /*
     * Normal product weight.
     *
     * Examples:
     * 250g
     * 500g
     * 1000g
     *
     * The server determines the actual price.
     */

    @Size(
            max = 20,
            message = "Weight is too long."
    )
    private String weight;


    /*
     * Normal product quantity.
     *
     * For sample packs the server validates the
     * selected flavour quantities separately.
     */

    @NotNull(message = "Quantity is required.")
    @Positive(message = "Quantity must be greater than zero.")
    @Max(
            value = 100,
            message = "Maximum quantity is 100."
    )
    private Integer quantity;


    /*
     * PRODUCT or SAMPLE_PACK
     */

    @Size(
            max = 20,
            message = "Item type is too long."
    )
    private String itemType;


    /*
     * SAMPLE_PACK size.
     *
     * Only:
     *
     * 16
     * 32
     */

    @Min(
            value = 16,
            message = "Invalid sample pack size."
    )
    @Max(
            value = 32,
            message = "Invalid sample pack size."
    )
    private Integer bundleSize;


    /*
     * SAMPLE PACK TYPE
     *
     * SINGLE
     * MIXED
     */

    @Size(
            max = 20,
            message = "Sample type is too long."
    )
    private String sampleType;


    /*
     * Selected flavours/products for the sample pack.
     *
     * SINGLE:
     *
     * [
     *   { productId: 1, quantity: 16 }
     * ]
     *
     * MIXED 16:
     *
     * [
     *   { productId: 1, quantity: 4 },
     *   { productId: 2, quantity: 4 },
     *   { productId: 3, quantity: 4 },
     *   { productId: 4, quantity: 4 }
     * ]
     *
     * MIXED 32:
     *
     * [
     *   { productId: 1, quantity: 8 },
     *   { productId: 2, quantity: 8 },
     *   { productId: 3, quantity: 8 },
     *   { productId: 4, quantity: 8 }
     * ]
     */

    private List<SampleProductRequest> sampleProducts;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public OrderItemRequest() {
    }


    // =====================================================
    // PRODUCT ID
    // =====================================================

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }


    // =====================================================
    // WEIGHT
    // =====================================================

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }


    // =====================================================
    // QUANTITY
    // =====================================================

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }


    // =====================================================
    // ITEM TYPE
    // =====================================================

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }


    // =====================================================
    // BUNDLE SIZE
    // =====================================================

    public Integer getBundleSize() {
        return bundleSize;
    }

    public void setBundleSize(Integer bundleSize) {
        this.bundleSize = bundleSize;
    }


    // =====================================================
    // SAMPLE TYPE
    // =====================================================

    public String getSampleType() {
        return sampleType;
    }

    public void setSampleType(String sampleType) {
        this.sampleType = sampleType;
    }


    // =====================================================
    // SAMPLE PRODUCTS
    // =====================================================

    public List<SampleProductRequest> getSampleProducts() {
        return sampleProducts;
    }

    public void setSampleProducts(
            List<SampleProductRequest> sampleProducts) {

        this.sampleProducts = sampleProducts;
    }
}