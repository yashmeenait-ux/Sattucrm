package repository;

import model.Review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository
        extends JpaRepository<Review, Integer> {

    List<Review> findByApprovedTrueOrderByCreatedAtDesc();

    List<Review> findByApprovedFalseOrderByCreatedAtDesc();

    List<Review> findByProductIdAndApprovedTrueOrderByCreatedAtDesc(
            String productId
    );

    /*
     * Prevent the same customer from reviewing
     * the same product for the same order more than once.
     */
    boolean existsByCustomerIdAndOrderIdAndProductId(
            Integer customerId,
            Integer orderId,
            String productId
    );
}