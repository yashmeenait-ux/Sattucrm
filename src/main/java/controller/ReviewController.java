package controller;

import model.Review;
import service.ReviewService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public ReviewController(
            ReviewService reviewService) {

        this.reviewService = reviewService;
    }


    // =========================================================
    // GET APPROVED REVIEWS
    // Used by homepage
    // =========================================================

    @GetMapping
    public ResponseEntity<List<Review>> getApprovedReviews() {

        return ResponseEntity.ok(
                reviewService.getApprovedReviews()
        );
    }


    // =========================================================
    // GET REVIEWS FOR PRODUCT
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Review>> getProductReviews(
            @PathVariable("productId") String productId) {

        return ResponseEntity.ok(
                reviewService.getApprovedReviewsByProduct(
                        productId
                )
        );
    }

    // =========================================================
    // SUBMIT REVIEW
    // =========================================================

    @PostMapping
    public ResponseEntity<?> createReview(
            @RequestBody Review review,
            Authentication authentication) {

        Review savedReview =
                reviewService.createReview(
                        review,
                        authentication
                );

        return ResponseEntity
                .status(
                        org.springframework.http.HttpStatus.CREATED
                )
                .body(savedReview);
    }


    // =========================================================
    // ADMIN - GET PENDING REVIEWS
    // =========================================================

    @GetMapping("/admin/pending")
    public ResponseEntity<List<Review>> getPendingReviews() {

        return ResponseEntity.ok(
                reviewService.getPendingReviews()
        );
    }


    // =========================================================
    // ADMIN - APPROVE REVIEW
    // =========================================================

    @PutMapping("/admin/{id}/approve")
    public ResponseEntity<?> approveReview(
            @PathVariable("id") Integer id) {

        Review updated =
                reviewService.approveReview(
                        id
                );

        return ResponseEntity.ok(
                updated
        );
    }


    // =========================================================
    // ADMIN - REJECT / DELETE REVIEW
    // =========================================================

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> deleteReview(
            @PathVariable("id") Integer id) {

        reviewService.deleteReview(
                id
        );

        return ResponseEntity.ok(
                "Review deleted successfully."
        );
    }
}