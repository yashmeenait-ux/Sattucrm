package repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import model.Order;

public interface OrderRepository
        extends JpaRepository<Order, Integer> {

    // Find one order belonging to a specific customer
    Optional<Order> findByIdAndEmail(
            Integer id,
            String email
    );

    // Find all orders belonging to a specific customer
    List<Order> findByEmailOrderByOrderDateDesc(
            String email
    );
}