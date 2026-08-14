package service;

import model.Order;
import model.OrderItem;
import model.Review;
import model.User;

import repository.OrderRepository;
import repository.ReviewRepository;
import repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ReviewService(
            ReviewRepository reviewRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }


    // =====================================================
    // CREATE REVIEW
    // =====================================================

    @Transactional
    public Review createReview(
            Review review,
            Authentication authentication) {

        // =================================================
        // AUTHENTICATION
        // =================================================

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new IllegalArgumentException(
                    "Please login before submitting a review."
            );
        }


        // =================================================
        // AUTHENTICATED EMAIL
        // =================================================

        String authenticatedEmail =
                authentication.getName();


        if (authenticatedEmail == null
                || authenticatedEmail.isBlank()) {

            throw new IllegalArgumentException(
                    "Unable to identify logged-in user."
            );
        }


        authenticatedEmail =
                authenticatedEmail
                        .trim()
                        .toLowerCase();


        // =================================================
        // FIND USER
        // =================================================

        User user =
                userRepository
                        .findByEmail(authenticatedEmail)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Authenticated user not found."
                                )
                        );


        // =================================================
        // BASIC VALIDATION
        // =================================================

        if (review == null) {

            throw new IllegalArgumentException(
                    "Review data cannot be empty."
            );
        }


        validateReview(review);


        // =================================================
        // REQUIRED ORDER ID
        // =================================================

        Integer orderId =
                review.getOrderId();


        if (orderId == null
                || orderId <= 0) {

            throw new IllegalArgumentException(
                    "Valid order ID is required."
            );
        }


        // =================================================
        // REQUIRED PRODUCT ID
        // =================================================

        String productId =
                review.getProductId();


        if (productId == null
                || productId.isBlank()) {

            throw new IllegalArgumentException(
                    "Valid product ID is required."
            );
        }


        productId =
                productId.trim();


        // =================================================
        // VERIFY ORDER OWNERSHIP
        // =================================================

        Order order =
                orderRepository
                        .findByIdAndEmail(
                                orderId,
                                authenticatedEmail
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Order not found or does not belong to you."
                                )
                        );


        // =================================================
        // VERIFY PRODUCT WAS PURCHASED
        // =================================================

        OrderItem purchasedItem =
                findPurchasedProduct(
                        order,
                        productId
                );


        if (purchasedItem == null) {

            throw new IllegalArgumentException(
                    "You can only review a product you purchased."
            );
        }


        // =================================================
        // DUPLICATE REVIEW CHECK
        // =================================================

        if (
                reviewRepository
                        .existsByCustomerIdAndOrderIdAndProductId(
                                user.getId(),
                                orderId,
                                productId
                        )
        ) {

            throw new IllegalArgumentException(
                    "You have already reviewed this product for this order."
            );
        }


        // =================================================
        // SERVER-CONTROLLED CUSTOMER DATA
        // =================================================

        review.setCustomerId(
                user.getId()
        );

        review.setCustomerName(
                user.getName()
        );


        // =================================================
        // SERVER-CONTROLLED PRODUCT DATA
        // =================================================

        review.setProductName(
                purchasedItem.getProductName()
        );


        // =================================================
        // SERVER-CONTROLLED APPROVAL
        // =================================================

        review.setApproved(
                false
        );


        // =================================================
        // SAVE
        // =================================================

        return reviewRepository.save(
                review
        );
    }


    // =====================================================
    // FIND PURCHASED PRODUCT
    // =====================================================

    private OrderItem findPurchasedProduct(
            Order order,
            String requestedProductId) {

        if (order == null
                || order.getItems() == null) {

            return null;
        }


        for (
                OrderItem item :
                order.getItems()
        ) {

            if (item == null
                    || item.getProductId() == null) {

                continue;
            }


            /*
             * SAMPLE_PACK uses productId = -1.
             *
             * Reviews are for actual products,
             * so sample-pack order items cannot
             * be used to fake a product purchase.
             */

            if (item.getProductId() <= 0) {

                continue;
            }


            if (
                    String.valueOf(
                            item.getProductId()
                    ).equals(
                            requestedProductId
                    )
            ) {

                return item;
            }
        }


        return null;
    }


    // =====================================================
    // VALIDATION
    // =====================================================

    private void validateReview(
            Review review) {

        Integer rating =
                review.getRating();


        if (rating == null
                || rating < 1
                || rating > 5) {

            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5."
            );
        }


        String comment =
                review.getComment();


        if (comment == null
                || comment.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Comment cannot be empty."
            );
        }


        if (comment.trim().length() > 1000) {

            throw new IllegalArgumentException(
                    "Comment cannot exceed 1000 characters."
            );
        }
    }


    // =====================================================
    // PUBLIC APPROVED REVIEWS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Review> getApprovedReviews() {

        return reviewRepository
                .findByApprovedTrueOrderByCreatedAtDesc();
    }


    // =====================================================
    // PUBLIC APPROVED REVIEWS BY PRODUCT
    // =====================================================

    @Transactional(readOnly = true)
    public List<Review> getApprovedReviewsByProduct(
            String productId) {

        if (productId == null
                || productId.isBlank()) {

            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }


        return reviewRepository
                .findByProductIdAndApprovedTrueOrderByCreatedAtDesc(
                        productId.trim()
                );
    }


    // =====================================================
    // ADMIN - PENDING REVIEWS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Review> getPendingReviews() {

        return reviewRepository
                .findByApprovedFalseOrderByCreatedAtDesc();
    }


    // =====================================================
    // ADMIN - APPROVE REVIEW
    // =====================================================

    @Transactional
    public Review approveReview(
            Integer id) {

        Review review =
                reviewRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Review not found."
                                )
                        );


        review.setApproved(
                true
        );


        return reviewRepository.save(
                review
        );
    }


    // =====================================================
    // ADMIN - DELETE REVIEW
    // =====================================================

    @Transactional
    public void deleteReview(
            Integer id) {

        if (
                !reviewRepository.existsById(id)
        ) {

            throw new IllegalArgumentException(
                    "Review not found."
            );
        }


        reviewRepository.deleteById(
                id
        );
    }
}