package com.Ecomerce.demo.Service;

import com.Ecomerce.demo.Dto.*;
import com.Ecomerce.demo.Entity.*;
import com.Ecomerce.demo.Repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    // 1️⃣ VIEW PRODUCTS
    @Override
    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .filter(Product::isActive)
                .map(this::mapToProductDtoWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ProductResponseDto> getProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository.findByActive(true, pageable);

        List<ProductResponseDto> dtoList = productPage.getContent()
                .stream()
                .map(this::mapToProductDtoWithImages)
                .collect(Collectors.toList());

        return new PageImpl<>(dtoList, pageable, productPage.getTotalElements());
    }

    // 2️⃣ ADD TO CART (WITH STOCK CHECK)
    @Override
    public void addToCart(String userEmail, AddToCartRequestDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.isActive()) {
            throw new RuntimeException("Product is not available");
        }

        if (product.getStock() <= 0) {
            throw new RuntimeException("Product is out of stock");
        }

        if (dto.getQuantity() > product.getStock()) {
            throw new RuntimeException("Only " + product.getStock() + " items available");
        }

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setUser(user);
                    c.setCartItems(new ArrayList<>());
                    return cartRepository.save(c);
                });

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setCart(cart);
                    ci.setProduct(product);
                    ci.setQuantity(0);
                    return ci;
                });

        int newQty = cartItem.getQuantity() + dto.getQuantity();

        if (newQty > product.getStock()) {
            throw new RuntimeException("Cannot add more than stock (" + product.getStock() + ")");
        }

        cartItem.setQuantity(newQty);
        cartItemRepository.save(cartItem);
    }

    // 3️⃣ VIEW CART
    @Override
    public CartResponseDto viewCart(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        List<CartItemResponseDto> items = cart.getCartItems()
                .stream()
                .map(ci -> {
                    CartItemResponseDto dto = new CartItemResponseDto();
                    dto.setProductId(ci.getProduct().getId());
                    dto.setProductName(ci.getProduct().getName());
                    dto.setPrice(ci.getProduct().getPrice());
                    dto.setQuantity(ci.getQuantity());

                    // Add product image URL to cart item
                    List<ProductImage> images = productImageRepository.findByProductId(ci.getProduct().getId());
                    if (!images.isEmpty()) {
                        // Get primary image or first image
                        Optional<ProductImage> primaryImage = images.stream()
                                .filter(ProductImage::isPrimary)
                                .findFirst();

                        if (primaryImage.isPresent()) {
                            dto.setImageUrl(primaryImage.get().getImageUrl());
                        } else {
                            dto.setImageUrl(images.get(0).getImageUrl());
                        }
                    }

                    return dto;
                })
                .collect(Collectors.toList());

        double total = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        CartResponseDto response = new CartResponseDto();
        response.setCartId(cart.getId());
        response.setItems(items);
        response.setTotalAmount(total);

        return response;
    }

    // 4️⃣ REMOVE ITEM FROM CART
    @Override
    public void removeFromCart(String userEmail, Long productId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Item not in cart"));

        cartItemRepository.delete(cartItem);
    }

    // 5️⃣ PLACE ORDER
    @Transactional
    @Override
    public void placeOrder(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        Order order = new Order();
        order.setUser(user);
        order.setStatus("PLACED");
        order.setCreatedAt(LocalDateTime.now());
        order.setOrderItems(new ArrayList<>());

        double totalAmount = 0;

        for (CartItem ci : cart.getCartItems()) {
            Product product = ci.getProduct();

            if (!product.isActive()) {
                throw new RuntimeException("Product " + product.getName() + " is no longer available");
            }

            if (product.getStock() < ci.getQuantity()) {
                throw new RuntimeException("Insufficient stock for " + product.getName());
            }

            product.setStock(product.getStock() - ci.getQuantity());
            productRepository.save(product);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(product.getPrice());

            order.getOrderItems().add(oi);
            totalAmount += product.getPrice() * ci.getQuantity();
        }

        order.setTotalAmount(totalAmount);
        orderRepository.save(order);

        cartItemRepository.deleteAll(cart.getCartItems());
    }

    // 6️⃣ VIEW MY ORDERS
    @Override
    public List<OrderResponseDto> viewMyOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user)
                .stream()
                .map(order -> {
                    OrderResponseDto dto = new OrderResponseDto();
                    dto.setOrderId(order.getId());
                    dto.setTotalAmount(order.getTotalAmount());
                    dto.setStatus(order.getStatus());
                    dto.setCreatedAt(order.getCreatedAt());

                    List<OrderItemResponseDto> items = order.getOrderItems().stream()
                            .map(oi -> {
                                OrderItemResponseDto i = new OrderItemResponseDto();
                                i.setProductId(oi.getProduct().getId());
                                i.setProductName(oi.getProduct().getName());
                                i.setQuantity(oi.getQuantity());
                                i.setPrice(oi.getPrice());

                                // Add product image to order item
                                List<ProductImage> images = productImageRepository.findByProductId(oi.getProduct().getId());
                                if (!images.isEmpty()) {
                                    Optional<ProductImage> primaryImage = images.stream()
                                            .filter(ProductImage::isPrimary)
                                            .findFirst();

                                    if (primaryImage.isPresent()) {
                                        i.setProductImageUrl(primaryImage.get().getImageUrl());
                                    } else {
                                        i.setProductImageUrl(images.get(0).getImageUrl());
                                    }
                                }

                                return i;
                            })
                            .collect(Collectors.toList());

                    dto.setItems(items);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void updateCartQuantity(String userEmail, UpdateCartQuantityDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.isActive()) {
            throw new RuntimeException("Product is no longer available");
        }

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Item not in cart"));

        if (dto.getQuantity() == 0) {
            cartItemRepository.delete(cartItem);
            return;
        }

        if (dto.getQuantity() < 0) {
            throw new RuntimeException("Quantity cannot be negative");
        }

        if (dto.getQuantity() > product.getStock()) {
            throw new RuntimeException("Only " + product.getStock() + " items available in stock");
        }

        cartItem.setQuantity(dto.getQuantity());
        cartItemRepository.save(cartItem);
    }

    // 7️⃣ CANCEL ORDER
    @Override
    public void cancelOrder(String userEmail, Long orderId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot cancel this order");
        }

        if ("CANCELLED".equals(order.getStatus())) {
            throw new RuntimeException("Order already cancelled");
        }

        if (!"PLACED".equals(order.getStatus()) && !"PROCESSING".equals(order.getStatus())) {
            throw new RuntimeException("Order cannot be cancelled at this stage");
        }

        for (OrderItem oi : order.getOrderItems()) {
            Product product = oi.getProduct();
            product.setStock(product.getStock() + oi.getQuantity());
            productRepository.save(product);
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    @Override
    public Page<ProductResponseDto> searchProducts(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository
                .findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword, keyword, pageable);

        List<ProductResponseDto> dtoList = productPage.getContent()
                .stream()
                .filter(Product::isActive)
                .map(this::mapToProductDtoWithImages)
                .collect(Collectors.toList());

        long total = productPage.getContent()
                .stream()
                .filter(Product::isActive)
                .count();

        return new PageImpl<>(dtoList, pageable, total);
    }

    @Override
    public ProductResponseDto getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.isActive()) {
            throw new RuntimeException("Product is not available");
        }

        return mapToProductDtoWithImages(product);
    }

    @Override
    public Page<ProductResponseDto> getProductsByCategory(Long categoryId, int page, int size) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository.findByCategoryEntity(category, pageable);

        List<ProductResponseDto> dtoList = productPage.getContent()
                .stream()
                .filter(Product::isActive)
                .map(this::mapToProductDtoWithImages)
                .collect(Collectors.toList());

        return new PageImpl<>(dtoList, pageable, dtoList.size());
    }

    @Override
    public List<CategoryResponseDto> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> {
                    CategoryResponseDto dto = new CategoryResponseDto();
                    dto.setId(category.getId());
                    dto.setName(category.getName());
                    dto.setDescription(category.getDescription());

                    long activeProductCount = category.getProducts()
                            .stream()
                            .filter(Product::isActive)
                            .count();
                    dto.setProductCount(activeProductCount);

                    return dto;
                })
                .collect(Collectors.toList());
    }

    // 🔁 HELPER METHOD to map Product to ProductResponseDto WITH IMAGES
    private ProductResponseDto mapToProductDtoWithImages(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());
        dto.setStock(product.getStock());
        dto.setActive(product.isActive());

        // Map images
        List<ProductImage> images = productImageRepository.findByProductId(product.getId());
        if (!images.isEmpty()) {
            List<ProductImageResponseDto> imageDtos = images.stream()
                    .map(img -> {
                        ProductImageResponseDto imgDto = new ProductImageResponseDto();
                        imgDto.setId(img.getId());
                        imgDto.setImageUrl(img.getImageUrl());
                        imgDto.setPrimary(img.isPrimary());
                        return imgDto;
                    })
                    .collect(Collectors.toList());
            dto.setImages(imageDtos);

            // Set primary image URL
            Optional<ProductImage> primaryImage = images.stream()
                    .filter(ProductImage::isPrimary)
                    .findFirst();

            if (primaryImage.isPresent()) {
                dto.setPrimaryImageUrl(primaryImage.get().getImageUrl());
            }
        }

        return dto;
    }

    // Simple mapper without images
    private ProductResponseDto mapToProductDtoSimple(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());
        dto.setStock(product.getStock());
        dto.setActive(product.isActive());
        return dto;
    }
}