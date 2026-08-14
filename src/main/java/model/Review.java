package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /*
     * SERVER-SIDE ownership reference.
     *
     * This value is taken from the authenticated User.
     * It is NEVER accepted from the frontend.
     *
     * nullable=true is intentional for compatibility with
     * existing historical reviews created before ownership
     * verification was implemented.
     */
    @Column(name = "customer_id")
    private Integer customerId;

    /*
     * Display name only.
     *
     * This is populated by the backend from User.name.
     * It is NOT trusted from the request.
     */
    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false)
    private Integer rating;

    @Column(nullable = false, length = 1000)
    private String comment;

    /*
     * Kept as String for compatibility with the existing
     * reviews table and public review API.
     *
     * Current Product.id is Integer, so the service validates
     * and converts the submitted value before saving.
     */
    @Column(length = 100)
    private String productId;

    /*
     * Display snapshot.
     *
     * This is populated by the backend from the purchased
     * product/order item, never trusted from the browser.
     */
    @Column(length = 255)
    private String productName;

    @Column
    private Integer orderId;

    /*
     * New reviews are always pending.
     */
    @Column(nullable = false)
    private Boolean approved = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // =====================================================
    // DEFAULT CONSTRUCTOR
    // =====================================================

    public Review() {
    }


    // =====================================================
    // PRE PERSIST
    // =====================================================

    @PrePersist
    protected void onCreate() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (approved == null) {
            approved = false;
        }
    }


    // =====================================================
    // GETTERS & SETTERS
    // =====================================================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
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

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}