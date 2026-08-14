package service;

import dto.OrderItemRequest;
import dto.OrderRequest;
import dto.SampleProductRequest;

import model.Order;
import model.OrderItem;
import model.Product;

import repository.OrderRepository;
import repository.ProductRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private static final double DELIVERY_FEE = 50.0;

    private static final String SAMPLE_PACK_NAME =
            "Flavoured Sattu Sample Pack";

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }


    // =====================================================
    // GET ALL ORDERS
    // ADMIN ONLY
    // =====================================================

    @Transactional(readOnly = true)
    public List<Order> getAllOrders(
            Authentication authentication) {

        requireAdmin(authentication);

        return orderRepository.findAll();
    }


    // =====================================================
    // GET MY ORDERS
    // CUSTOMER = OWN ORDERS ONLY
    // =====================================================

    @Transactional(readOnly = true)
    public List<Order> getMyOrders(
            Authentication authentication) {

        requireAuthenticated(authentication);

        if (isAdmin(authentication)) {

            throw new IllegalArgumentException(
                    "Admins should use /api/orders."
            );
        }

        String customerEmail =
                getAuthenticatedEmail(authentication);

        return orderRepository
                .findByEmailOrderByOrderDateDesc(
                        customerEmail
                );
    }


    // =====================================================
    // GET SINGLE ORDER
    // ADMIN = ANY ORDER
    // CUSTOMER = OWN ORDER ONLY
    // =====================================================

    @Transactional(readOnly = true)
    public Optional<Order> getOrderById(
            Integer id,
            Authentication authentication) {

        requireAuthenticated(authentication);

        if (isAdmin(authentication)) {

            return orderRepository.findById(id);
        }

        String customerEmail =
                getAuthenticatedEmail(authentication);

        return orderRepository.findByIdAndEmail(
                id,
                customerEmail
        );
    }


    // =====================================================
    // CREATE ORDER
    // =====================================================

    @Transactional
    public Order createOrder(
            OrderRequest request,
            Authentication authentication) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Order data cannot be empty."
            );
        }

        requireAuthenticated(authentication);

        String authenticatedEmail =
                getAuthenticatedEmail(authentication);

        Order order =
                new Order();


        // =================================================
        // SHIPPING INFORMATION
        // =================================================

        order.setCustomerName(
                request.getCustomerName().trim()
        );

        order.setMobile(
                request.getMobile().trim()
        );

        order.setAddress(
                request.getAddress().trim()
        );

        order.setCity(
                request.getCity().trim()
        );

        order.setState(
                request.getState().trim()
        );

        order.setPincode(
                request.getPincode().trim()
        );


        /*
         * Account identity always comes from
         * Spring Security Authentication.
         *
         * Never trust request.getEmail().
         */

        order.setEmail(
                authenticatedEmail
        );


        // =================================================
        // PAYMENT METHOD
        // =================================================

        if (request.getPaymentMethod() != null) {

            order.setPaymentMethod(
                    request.getPaymentMethod().trim()
            );
        }


        // =================================================
        // SERVER CONTROLLED VALUES
        // =================================================

        order.setOrderDate(
                LocalDateTime.now()
        );

        order.setStatus(
                "Pending"
        );


        // =================================================
        // ITEMS
        // =================================================

        double calculatedSubtotal = 0.0;

        if (request.getItems() == null
                || request.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "Order must contain at least one item."
            );
        }


        for (
                OrderItemRequest itemRequest :
                request.getItems()
        ) {

            if (itemRequest == null) {

                throw new IllegalArgumentException(
                        "Invalid cart item."
                );
            }


            // ---------------------------------------------
            // QUANTITY
            // ---------------------------------------------

            Integer quantity =
                    itemRequest.getQuantity();

            if (quantity == null
                    || quantity <= 0
                    || quantity > 100) {

                throw new IllegalArgumentException(
                        "Quantity must be between 1 and 100."
                );
            }


            // ---------------------------------------------
            // ITEM TYPE
            // ---------------------------------------------

            String itemType =
                    itemRequest.getItemType();

            if (
                    itemType != null
                    && !itemType.isBlank()
                    && !"PRODUCT".equalsIgnoreCase(itemType)
                    && !"SAMPLE_PACK".equalsIgnoreCase(itemType)
            ) {

                throw new IllegalArgumentException(
                        "Invalid item type."
                );
            }


            // =================================================
            // SAMPLE PACK
            // =================================================

            if (
                    "SAMPLE_PACK".equalsIgnoreCase(
                            itemType
                    )
            ) {

                calculatedSubtotal +=
                        addSamplePackItem(
                                order,
                                itemRequest,
                                quantity
                        );

                continue;
            }


            // =================================================
            // NORMAL PRODUCT
            // =================================================

            calculatedSubtotal +=
                    addProductItem(
                            order,
                            itemRequest,
                            quantity
                    );
        }


        // =====================================================
        // TOTAL
        // =====================================================

        if (
                !Double.isFinite(
                        calculatedSubtotal
                )
                || calculatedSubtotal < 0
        ) {

            throw new IllegalArgumentException(
                    "Unable to calculate order total."
            );
        }


        double deliveryFee =
                calculatedSubtotal > 0
                        ? DELIVERY_FEE
                        : 0.0;


        double verifiedTotal =
                calculatedSubtotal
                        + deliveryFee;


        if (!Double.isFinite(
                verifiedTotal
        )) {

            throw new IllegalArgumentException(
                    "Invalid order total."
            );
        }


        // =====================================================
        // SERVER CONTROLLED TOTALS
        // =====================================================

        order.setSubtotal(
                calculatedSubtotal
        );

        order.setDeliveryFee(
                deliveryFee
        );

        order.setTotalAmount(
                verifiedTotal
        );


        // =====================================================
        // SAVE
        // =====================================================

        return orderRepository.save(order);
    }


    // =====================================================
    // ADD SAMPLE PACK
    // =====================================================

    private double addSamplePackItem(
            Order order,
            OrderItemRequest itemRequest,
            Integer quantity) {

        Integer bundleSize =
                itemRequest.getBundleSize();


        // =================================================
        // BUNDLE SIZE
        // =================================================

        if (
                bundleSize == null
                || (
                        bundleSize != 16
                        && bundleSize != 32
                )
        ) {

            throw new IllegalArgumentException(
                    "Invalid sample pack size. "
                            + "Only 16 or 32 are allowed."
            );
        }


        // =================================================
        // SAMPLE TYPE
        // =================================================

        String sampleType =
                itemRequest.getSampleType();


        if (
                sampleType == null
                || sampleType.isBlank()
        ) {

            throw new IllegalArgumentException(
                    "Sample pack type is required."
            );
        }


        sampleType =
                sampleType
                        .trim()
                        .toUpperCase();


        if (
                !sampleType.equals("SINGLE")
                && !sampleType.equals("MIXED")
        ) {

            throw new IllegalArgumentException(
                    "Invalid sample pack type."
            );
        }


        // =================================================
        // SELECTED FLAVOURS
        // =================================================

        List<SampleProductRequest> sampleProducts =
                itemRequest.getSampleProducts();


        if (
                sampleProducts == null
                || sampleProducts.isEmpty()
        ) {

            throw new IllegalArgumentException(
                    "Sample flavour selection is required."
            );
        }


        // =================================================
        // SINGLE FLAVOUR
        // =================================================

        if ("SINGLE".equals(sampleType)) {

            return addSingleFlavourSamplePack(
                    order,
                    sampleProducts,
                    bundleSize,
                    quantity
            );
        }


        // =================================================
        // MIXED FLAVOUR
        // =================================================

        return addMixedFlavourSamplePack(
                order,
                sampleProducts,
                bundleSize,
                quantity
        );
    }


    // =====================================================
    // SINGLE FLAVOUR SAMPLE PACK
    // =====================================================

    private double addSingleFlavourSamplePack(
            Order order,
            List<SampleProductRequest> sampleProducts,
            Integer bundleSize,
            Integer quantity) {


        if (sampleProducts.size() != 1) {

            throw new IllegalArgumentException(
                    "Single-flavour pack must contain "
                            + "exactly one flavour."
            );
        }


        SampleProductRequest selected =
                sampleProducts.get(0);


        if (
                selected == null
                || selected.getProductId() == null
                || selected.getQuantity() == null
        ) {

            throw new IllegalArgumentException(
                    "Invalid sample flavour."
            );
        }


        // =================================================
        // SINGLE FLAVOUR QUANTITY
        // =================================================

        if (
                !selected.getQuantity()
                        .equals(bundleSize)
        ) {

            throw new IllegalArgumentException(
                    "Single-flavour quantity must match "
                            + "the sample pack size."
            );
        }


        // =================================================
        // GET PRODUCT FROM DATABASE
        // =================================================

        Product product =
                productRepository
                        .findById(
                                selected.getProductId()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Sample flavour product not found."
                                )
                        );


        // =================================================
        // TRUSTED 30g PRICE
        // =================================================

        Double price30g =
                product.getPrice30g();


        validateSamplePrice(
                price30g
        );


        // =================================================
        // CALCULATE PACK PRICE
        // =================================================

        double packPrice =
                price30g
                        * bundleSize;


        if (
                !Double.isFinite(packPrice)
                || packPrice < 0
        ) {

            throw new IllegalArgumentException(
                    "Invalid sample pack price."
            );
        }


        // =================================================
        // CREATE ORDER ITEM
        // =================================================

        OrderItem item =
                new OrderItem();


        item.setProductId(
                product.getId()
        );


        item.setProductName(
                product.getName()
                        + " Sample Pack"
        );


        item.setImageUrl(
                product.getImageUrl()
        );


        /*
         * IMPORTANT:
         *
         * Price comes from Product.price30g
         * in the database.
         *
         * Frontend price is ignored.
         */

        item.setPrice(
                packPrice
        );


        item.setWeight(
                bundleSize
                        + " x 30g"
        );


        item.setQuantity(
                quantity
        );


        item.setItemType(
                "SAMPLE_PACK"
        );


        item.setBundleSize(
                bundleSize
        );


        item.setBundleDetails(
                product.getName()
                        + " x"
                        + bundleSize
        );


        order.addItem(
                item
        );


        return packPrice * quantity;
    }


    // =====================================================
    // MIXED FLAVOUR SAMPLE PACK
    // =====================================================

    private double addMixedFlavourSamplePack(
            Order order,
            List<SampleProductRequest> sampleProducts,
            Integer bundleSize,
            Integer quantity) {


        // =================================================
        // EXACTLY FOUR FLAVOURS
        // =================================================

        if (sampleProducts.size() != 4) {

            throw new IllegalArgumentException(
                    "Mixed sample pack must contain "
                            + "exactly 4 flavours."
            );
        }


        // =================================================
        // REQUIRED QUANTITY PER FLAVOUR
        // =================================================

        int expectedQuantityPerFlavour =
                bundleSize == 16
                        ? 4
                        : 8;


        double packPrice =
                0.0;


        StringBuilder bundleDetails =
                new StringBuilder();


        // =================================================
        // PROCESS EACH FLAVOUR
        // =================================================

        for (
                int i = 0;
                i < sampleProducts.size();
                i++
        ) {

            SampleProductRequest selected =
                    sampleProducts.get(i);


            if (
                    selected == null
                    || selected.getProductId() == null
                    || selected.getQuantity() == null
            ) {

                throw new IllegalArgumentException(
                        "Invalid mixed sample flavour."
                );
            }


            // =================================================
            // ENFORCE 4 + 4 + 4 + 4
            // OR
            // 8 + 8 + 8 + 8
            // =================================================

            if (
                    !selected.getQuantity()
                            .equals(
                                    expectedQuantityPerFlavour
                            )
            ) {

                throw new IllegalArgumentException(
                        "Each mixed flavour must contain "
                                + expectedQuantityPerFlavour
                                + " packets."
                );
            }


            // =================================================
            // GET PRODUCT FROM DATABASE
            // =================================================

            Product product =
                    productRepository
                            .findById(
                                    selected.getProductId()
                            )
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Sample flavour product not found."
                                    )
                            );


            // =================================================
            // TRUSTED 30g PRICE
            // =================================================

            Double price30g =
                    product.getPrice30g();


            validateSamplePrice(
                    price30g
            );


            // =================================================
            // ADD FLAVOUR PRICE
            // =================================================

            double flavourSubtotal =
                    price30g
                            * expectedQuantityPerFlavour;


            if (
                    !Double.isFinite(
                            flavourSubtotal
                    )
                    || flavourSubtotal < 0
            ) {

                throw new IllegalArgumentException(
                        "Invalid sample flavour price."
                );
            }


            packPrice +=
                    flavourSubtotal;


            // =================================================
            // BUNDLE DESCRIPTION
            // =================================================

            if (i > 0) {

                bundleDetails
                        .append(", ");
            }


            bundleDetails
                    .append(
                            product.getName()
                    )
                    .append(" x")
                    .append(
                            expectedQuantityPerFlavour
                    );
        }


        // =================================================
        // FINAL PACK PRICE VALIDATION
        // =================================================

        if (
                !Double.isFinite(
                        packPrice
                )
                || packPrice < 0
        ) {

            throw new IllegalArgumentException(
                    "Invalid mixed sample pack price."
            );
        }


        // =================================================
        // CREATE ORDER ITEM
        // =================================================

        OrderItem item =
                new OrderItem();


        /*
         * Mixed pack contains multiple products,
         * therefore productId remains -1.
         */

        item.setProductId(
                -1
        );


        item.setProductName(
                SAMPLE_PACK_NAME
        );


        /*
         * Trusted server-calculated price.
         */

        item.setPrice(
                packPrice
        );


        item.setWeight(
                bundleSize
                        + " x 30g"
        );


        item.setQuantity(
                quantity
        );


        item.setItemType(
                "SAMPLE_PACK"
        );


        item.setBundleSize(
                bundleSize
        );


        item.setBundleDetails(
                bundleDetails.toString()
        );


        order.addItem(
                item
        );


        return packPrice * quantity;
    }


    // =====================================================
    // VALIDATE SAMPLE PRICE
    // =====================================================

    private void validateSamplePrice(
            Double price30g) {

        if (
                price30g == null
                || !Double.isFinite(
                        price30g
                )
                || price30g < 0
        ) {

            throw new IllegalArgumentException(
                    "Product has an invalid 30g sample price."
            );
        }
    }


    // =====================================================
    // ADD NORMAL PRODUCT
    // =====================================================

    private double addProductItem(
            Order order,
            OrderItemRequest itemRequest,
            Integer quantity) {


        Integer productId =
                itemRequest.getProductId();


        if (
                productId == null
                || productId <= 0
        ) {

            throw new IllegalArgumentException(
                    "Valid product ID is required."
            );
        }


        // =================================================
        // GET PRODUCT FROM DATABASE
        // =================================================

        Product product =
                productRepository
                        .findById(
                                productId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Product not found."
                                )
                        );


        // =================================================
        // WEIGHT
        // =================================================

        String weight =
                itemRequest.getWeight();


        if (
                weight == null
                || weight.trim().isEmpty()
        ) {

            throw new IllegalArgumentException(
                    "Product weight is required."
            );
        }


        weight =
                weight
                        .trim()
                        .toLowerCase();


        // =================================================
        // OFFICIAL PRICE
        // =================================================

        Double officialPrice =
                getOfficialPrice(
                        product,
                        weight
                );


        // =================================================
        // FINITE PRICE
        // =================================================

        if (
                officialPrice == null
                || !Double.isFinite(
                        officialPrice
                )
                || officialPrice < 0
        ) {

            throw new IllegalArgumentException(
                    "Product has an invalid price."
            );
        }


        // =================================================
        // CREATE SERVER-SIDE ITEM
        // =================================================

        OrderItem item =
                new OrderItem();


        item.setProductId(
                product.getId()
        );


        item.setProductName(
                product.getName()
        );


        item.setImageUrl(
                product.getImageUrl()
        );


        /*
         * IMPORTANT:
         *
         * Price comes from the database.
         * Frontend price is completely ignored.
         */

        item.setPrice(
                officialPrice
        );


        item.setWeight(
                weight
        );


        item.setQuantity(
                quantity
        );


        item.setItemType(
                "PRODUCT"
        );


        order.addItem(
                item
        );


        return officialPrice * quantity;
    }


    // =====================================================
    // GET OFFICIAL PRODUCT PRICE
    // =====================================================

    private Double getOfficialPrice(
            Product product,
            String weight) {


        switch (weight) {

            case "250g":
            case "250 g":

                return product.getPrice250g();


            case "500g":
            case "500 g":

                return product.getPrice500g();


            case "1000g":
            case "1000 g":
            case "1kg":
            case "1 kg":

                return product.getPrice1000g();


            default:

                throw new IllegalArgumentException(
                        "Invalid product weight."
                );
        }
    }


    // =====================================================
    // UPDATE ORDER STATUS
    // ADMIN ONLY
    // =====================================================

    @Transactional
    public Order updateOrderStatus(
            Integer id,
            String status,
            Authentication authentication) {

        requireAdmin(authentication);


        if (
                status == null
                || status.trim().isEmpty()
        ) {

            throw new IllegalArgumentException(
                    "Order status is required."
            );
        }


        String normalizedStatus =
                status.trim();


        if (
                !normalizedStatus.equalsIgnoreCase("Pending")
                && !normalizedStatus.equalsIgnoreCase("Confirmed")
                && !normalizedStatus.equalsIgnoreCase("Shipped")
                && !normalizedStatus.equalsIgnoreCase("Delivered")
                && !normalizedStatus.equalsIgnoreCase("Cancelled")
        ) {

            throw new IllegalArgumentException(
                    "Invalid order status."
            );
        }


        Order order =
                orderRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Order not found."
                                )
                        );


        order.setStatus(
                normalizedStatus
        );


        return orderRepository.save(
                order
        );
    }


    // =====================================================
    // AUTHORIZATION
    // =====================================================

    private void requireAuthenticated(
            Authentication authentication) {

        if (
                authentication == null
                || !authentication.isAuthenticated()
        ) {

            throw new org.springframework.security.authentication
                    .AuthenticationCredentialsNotFoundException(
                            "Please login."
                    );
        }


        String email =
                getAuthenticatedEmail(
                        authentication
                );


        if (
                email == null
                || email.isBlank()
        ) {

            throw new org.springframework.security.authentication
                    .AuthenticationCredentialsNotFoundException(
                            "Unable to identify logged-in user."
                    );
        }
    }


    private void requireAdmin(
            Authentication authentication) {

        if (!isAdmin(authentication)) {

            throw new AccessDeniedException(
                    "Access denied."
            );
        }
    }


    // =====================================================
    // CHECK ADMIN
    // =====================================================

    private boolean isAdmin(
            Authentication authentication) {

        if (authentication == null) {

            return false;
        }


        return authentication
                .getAuthorities()
                .stream()
                .map(
                        GrantedAuthority::getAuthority
                )
                .anyMatch(
                        authority ->
                                authority.equals(
                                        "ROLE_ADMIN"
                                )
                );
    }


    // =====================================================
    // GET AUTHENTICATED EMAIL
    // =====================================================

    private String getAuthenticatedEmail(
            Authentication authentication) {

        if (authentication == null) {

            return null;
        }


        // =================================================
        // GOOGLE LOGIN
        // =================================================

        Object principal =
                authentication.getPrincipal();


        if (
                principal instanceof OAuth2User googleUser
        ) {

            String email =
                    googleUser.getAttribute(
                            "email"
                    );


            if (
                    email != null
                    && !email.isBlank()
            ) {

                return email
                        .trim()
                        .toLowerCase();
            }
        }


        // =================================================
        // NORMAL EMAIL/PASSWORD LOGIN
        // =================================================

        String username =
                authentication.getName();


        if (
                username != null
                && !username.isBlank()
        ) {

            return username
                    .trim()
                    .toLowerCase();
        }


        return null;
    }
}