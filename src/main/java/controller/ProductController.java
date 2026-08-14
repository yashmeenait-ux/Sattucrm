package controller;

import dto.ProductRequest;
import model.Product;
import service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService) {

        this.productService =
                productService;
    }

    // =====================================================
    // GET ALL
    // =====================================================

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {

        return ResponseEntity.ok(
                productService.getAllProducts()
        );
    }

    // =====================================================
    // GET BY ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Integer id) {

        if (id == null || id <= 0) {

            return ResponseEntity
                    .badRequest()
                    .build();
        }

        Product product =
                productService.getProductById(id);

        if (product == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(product);
    }

    // =====================================================
    // CREATE
    // =====================================================

    @PostMapping
    public ResponseEntity<?> createProduct(
            @Valid
            @RequestBody ProductRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            getValidationMessage(
                                    bindingResult
                            )
                    );
        }

        try {

            Product saved =
                    productService.createProduct(
                            request
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(saved);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // UPDATE
    // =====================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Integer id,
            @Valid
            @RequestBody ProductRequest request,
            BindingResult bindingResult) {

        if (id == null || id <= 0) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            "Invalid product ID."
                    );
        }

        if (bindingResult.hasErrors()) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            getValidationMessage(
                                    bindingResult
                            )
                    );
        }

        try {

            Product updated =
                    productService.updateProduct(
                            id,
                            request
                    );

            if (updated == null) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(
                                "Product not found."
                        );
            }

            return ResponseEntity.ok(updated);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // DELETE
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Integer id) {

        if (id == null || id <= 0) {

            return ResponseEntity
                    .badRequest()
                    .body("Invalid product ID.");
        }

        productService.deleteProduct(id);

        return ResponseEntity
                .ok()
                .build();
    }

    // =====================================================
    // VALIDATION MESSAGE
    // =====================================================

    private String getValidationMessage(
            BindingResult bindingResult) {

        return bindingResult
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error ->
                        error.getDefaultMessage()
                )
                .orElse(
                        "Invalid product data."
                );
    }
}