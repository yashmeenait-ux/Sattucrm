package controller;

import model.Order;
import service.OrderService;

import dto.OrderRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(
            OrderService orderService) {

        this.orderService =
                orderService;
    }

    // =====================================================
    // GET ALL ORDERS
    // ADMIN ONLY
    // =====================================================

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders(
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getAllOrders(
                        authentication
                )
        );
    }

    // =====================================================
    // GET MY ORDERS
    // CUSTOMER = OWN ORDERS ONLY
    // =====================================================

    @GetMapping("/my")
    public ResponseEntity<List<Order>> getMyOrders(
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getMyOrders(
                        authentication
                )
        );
    }

    // =====================================================
    // GET SINGLE ORDER
    // ADMIN = ANY ORDER
    // CUSTOMER = OWN ORDER ONLY
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable("id") Integer id,
            Authentication authentication) {

        Optional<Order> order =
                orderService.getOrderById(
                        id,
                        authentication
                );

        return order
                .map(ResponseEntity::ok)
                .orElseGet(
                        () ->
                                ResponseEntity
                                        .status(
                                                HttpStatus.FORBIDDEN
                                        )
                                        .build()
                );
    }

    // =====================================================
    // CREATE ORDER
    // =====================================================

    @PostMapping
    public ResponseEntity<Order> createOrder(
            @Valid
            @RequestBody(required = false)
            OrderRequest request,
            Authentication authentication) {

        Order savedOrder =
                orderService.createOrder(
                        request,
                        authentication
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedOrder);
    }

    // =====================================================
    // UPDATE ORDER STATUS
    // ADMIN ONLY
    // =====================================================

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable("id") Integer id,
            @RequestParam String status,
            Authentication authentication) {

        Order updatedOrder =
                orderService.updateOrderStatus(
                        id,
                        status,
                        authentication
                );

        return ResponseEntity.ok(
                updatedOrder
        );
    }
}