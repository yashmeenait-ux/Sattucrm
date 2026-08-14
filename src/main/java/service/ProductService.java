package service;

import dto.ProductRequest;
import model.Product;
import repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // =====================================================
    // GET ALL PRODUCTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }


    // =====================================================
    // GET PRODUCT BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public Product getProductById(Integer id) {

        return productRepository.findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Product not found."
                        )
                );
    }


    // =====================================================
    // CREATE PRODUCT
    // =====================================================

    public Product createProduct(ProductRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Product data cannot be empty."
            );
        }

        Product product = new Product();

        product.setName(
                request.getName()
        );

        // =================================================
        // PRICES
        // =================================================

        product.setPrice30g(
                request.getPrice30g()
        );

        product.setPrice250g(
                request.getPrice250g()
        );

        product.setPrice500g(
                request.getPrice500g()
        );

        product.setPrice1000g(
                request.getPrice1000g()
        );

        // =================================================
        // OTHER DATA
        // =================================================

        product.setDescription(
                request.getDescription()
        );

        product.setImageUrl(
                request.getImageUrl()
        );

        return productRepository.save(product);
    }


    // =====================================================
    // UPDATE PRODUCT
    // =====================================================

    public Product updateProduct(
            Integer id,
            ProductRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Product data cannot be empty."
            );
        }

        Product product =
                productRepository.findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Product not found."
                                )
                        );

        // =================================================
        // BASIC DATA
        // =================================================

        product.setName(
                request.getName()
        );

        product.setDescription(
                request.getDescription()
        );

        product.setImageUrl(
                request.getImageUrl()
        );

        // =================================================
        // PRICES
        // =================================================

        product.setPrice30g(
                request.getPrice30g()
        );

        product.setPrice250g(
                request.getPrice250g()
        );

        product.setPrice500g(
                request.getPrice500g()
        );

        product.setPrice1000g(
                request.getPrice1000g()
        );

        return productRepository.save(product);
    }


    // =====================================================
    // DELETE PRODUCT
    // =====================================================

    public void deleteProduct(Integer id) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Product not found."
                                )
                        );

        productRepository.delete(product);
    }
}