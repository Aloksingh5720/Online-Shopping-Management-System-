package com.Ecomerce.demo.Service;

import com.Ecomerce.demo.Dto.*;
import com.Ecomerce.demo.Entity.*;
import com.Ecomerce.demo.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    @Value("${upload.directory:uploads}")
    private String uploadDirectory;

    // ➕ ADD PRODUCT
    @Override
    public ProductResponseDto addProduct(ProductRequestDto dto) {
        Category category = null;
        if (dto.getCategory() != null && !dto.getCategory().isEmpty()) {
            category = categoryRepository.findByName(dto.getCategory())
                    .orElseGet(() -> {
                        Category newCategory = Category.builder()
                                .name(dto.getCategory())
                                .description("Auto-generated category")
                                .build();
                        return categoryRepository.save(newCategory);
                    });
        }

        Product product = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .category(dto.getCategory())
                .categoryEntity(category)
                .images(new ArrayList<>())
                .active(true)
                .build();

        Product saved = productRepository.save(product);
        return mapToDto(saved);
    }

    // ✏ UPDATE PRODUCT
    @Override
    public ProductResponseDto updateProduct(Long productId, ProductRequestDto dto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        product.setActive(true);

        // Update category entity if needed
        if (dto.getCategory() != null && !dto.getCategory().isEmpty()) {
            Category category = categoryRepository.findByName(dto.getCategory())
                    .orElseGet(() -> {
                        Category newCategory = Category.builder()
                                .name(dto.getCategory())
                                .description("Auto-generated category")
                                .build();
                        return categoryRepository.save(newCategory);
                    });
            product.setCategoryEntity(category);
        }

        return mapToDto(productRepository.save(product));
    }

    // ❌ DELETE PRODUCT (Soft delete)
    @Override
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setActive(false);
        productRepository.save(product);
    }

    // 📦 VIEW ALL PRODUCTS (Active only)
    @Override
    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .filter(Product::isActive)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // 📜 VIEW ALL ORDERS
    @Override
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToOrderDto)
                .collect(Collectors.toList());
    }

    // 🔍 GET SINGLE PRODUCT
    @Override
    public ProductResponseDto getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDto(product);
    }

    // 🔍 FILTER PRODUCTS
    @Override
    public List<ProductResponseDto> filterProducts(String category, Double minPrice, Double maxPrice) {
        List<Product> products = productRepository.findAll()
                .stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());

        // Apply filters
        if (category != null && !category.isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(category))
                    .collect(Collectors.toList());
        }

        if (minPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() >= minPrice)
                    .collect(Collectors.toList());
        }

        if (maxPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() <= maxPrice)
                    .collect(Collectors.toList());
        }

        return products.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // 🖼️ UPLOAD PRODUCT IMAGES
    @Override
    public String uploadProductImages(Long productId, List<MultipartFile> files) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDirectory);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
            } catch (IOException e) {
                throw new RuntimeException("Could not create upload directory");
            }
        }

        int primaryCount = 0;
        for (MultipartFile file : files) {
            try {
                // Generate unique filename
                String filename = System.currentTimeMillis() + "_" +
                        UUID.randomUUID().toString().substring(0, 8) + "_" +
                        file.getOriginalFilename();

                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath);

                // Create ProductImage entity
                ProductImage image = ProductImage.builder()
                        .imageUrl("/uploads/" + filename)
                        .product(product)
                        .isPrimary(primaryCount == 0)
                        .build();

                productImageRepository.save(image);
                primaryCount++;

            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image: " + file.getOriginalFilename());
            }
        }

        return files.size() + " images uploaded successfully";
    }

    // 📊 UPDATE STOCK
    @Override
    public String updateStock(Long productId, int quantity, String operation) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if ("ADD".equalsIgnoreCase(operation)) {
            product.setStock(product.getStock() + quantity);
        } else if ("REMOVE".equalsIgnoreCase(operation)) {
            if (product.getStock() < quantity) {
                throw new RuntimeException("Cannot remove more stock than available");
            }
            product.setStock(product.getStock() - quantity);
        } else if ("SET".equalsIgnoreCase(operation)) {
            product.setStock(quantity);
        } else {
            throw new RuntimeException("Invalid operation. Use 'ADD', 'REMOVE', or 'SET'");
        }

        productRepository.save(product);
        return "Stock updated successfully. New stock: " + product.getStock();
    }

    // ⚠️ LOW STOCK ALERTS
    @Override
    public List<ProductResponseDto> getLowStockProducts(int threshold) {
        return productRepository.findAll()
                .stream()
                .filter(p -> p.isActive() && p.getStock() <= threshold)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // 📝 UPDATE ORDER STATUS
    @Override
    public String updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Validate status
        List<String> validStatuses = Arrays.asList(
                "PLACED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED", "REFUNDED"
        );

        String upperStatus = status.toUpperCase();
        if (!validStatuses.contains(upperStatus)) {
            throw new RuntimeException("Invalid status. Valid statuses: " + validStatuses);
        }

        order.setStatus(upperStatus);
        orderRepository.save(order);
        return "Order status updated to: " + upperStatus;
    }

    // 🔍 GET SINGLE ORDER
    @Override
    public OrderResponseDto getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return mapToOrderDto(order);
    }

    // 📈 ORDER ANALYTICS
    @Override
    public OrderAnalyticsDto getOrderAnalytics(String period) {
        OrderAnalyticsDto analytics = new OrderAnalyticsDto();
        List<Order> allOrders = orderRepository.findAll();

        // Filter by period if specified
        List<Order> filteredOrders = allOrders;
        if (period != null && !period.isEmpty()) {
            LocalDateTime cutoff = getCutoffDate(period);
            filteredOrders = allOrders.stream()
                    .filter(order -> order.getCreatedAt() != null && order.getCreatedAt().isAfter(cutoff))
                    .collect(Collectors.toList());
        }

        // Calculate analytics
        analytics.setTotalOrders((long) filteredOrders.size());
        analytics.setTotalRevenue(
                filteredOrders.stream()
                        .mapToDouble(Order::getTotalAmount)
                        .sum()
        );
        analytics.setAverageOrderValue(
                filteredOrders.isEmpty() ? 0 :
                        analytics.getTotalRevenue() / filteredOrders.size()
        );
        analytics.setPendingOrders(
                filteredOrders.stream()
                        .filter(o -> "PLACED".equals(o.getStatus()) || "PROCESSING".equals(o.getStatus()))
                        .count()
        );
        analytics.setCompletedOrders(
                filteredOrders.stream()
                        .filter(o -> "DELIVERED".equals(o.getStatus()))
                        .count()
        );
        analytics.setCancelledOrders(
                filteredOrders.stream()
                        .filter(o -> "CANCELLED".equals(o.getStatus()) || "REFUNDED".equals(o.getStatus()))
                        .count()
        );

        return analytics;
    }

    // 👥 GET ALL USERS
    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
    }

    // 🔒 UPDATE USER STATUS
    @Override
    public String updateUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(active);
        userRepository.save(user);
        return "User " + (active ? "activated" : "deactivated") + " successfully";
    }

    // 🏷️ CREATE CATEGORY
    @Override
    public CategoryResponseDto createCategory(CategoryRequestDto dto) {
        if (categoryRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Category '" + dto.getName() + "' already exists");
        }

        Category category = Category.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();

        Category saved = categoryRepository.save(category);
        return mapToCategoryDto(saved);
    }

    // 🏷️ GET ALL CATEGORIES
    @Override
    public List<CategoryResponseDto> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::mapToCategoryDto)
                .collect(Collectors.toList());
    }

    // 📦 GET PRODUCTS BY CATEGORY (PAGINATED)

    // To this (change return type to Page<ProductResponseDto>):
    @Override
    public Page<ProductResponseDto> getProductsByCategory(Long categoryId, int page, int size) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository.findByCategoryEntity(category, pageable);

        List<ProductResponseDto> dtoList = productPage.getContent()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return new PageImpl<>(dtoList, pageable, productPage.getTotalElements());
    }


    // 🔁 HELPER METHODS
    private ProductResponseDto mapToDto(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());
        dto.setStock(product.getStock());
        dto.setActive(product.isActive());

        // Add images if available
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

            // Set primary image
            images.stream()
                    .filter(ProductImage::isPrimary)
                    .findFirst()
                    .ifPresent(primaryImg -> dto.setPrimaryImageUrl(primaryImg.getImageUrl()));
        }

        return dto;
    }

    private OrderResponseDto mapToOrderDto(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());

        // Map order items
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            List<OrderItemResponseDto> itemDtos = order.getOrderItems().stream()
                    .map(item -> {
                        OrderItemResponseDto itemDto = new OrderItemResponseDto();
                        itemDto.setProductName(item.getProduct().getName());
                        itemDto.setQuantity(item.getQuantity());
                        itemDto.setPrice(item.getPrice());
                        return itemDto;
                    })
                    .collect(Collectors.toList());
            dto.setItems(itemDtos);
        }

        return dto;
    }

    private UserResponseDto mapToUserDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setActive(user.isActive());
        return dto;
    }

    private CategoryResponseDto mapToCategoryDto(Category category) {
        CategoryResponseDto dto = new CategoryResponseDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setProductCount((long) (category.getProducts() != null ? category.getProducts().size() : 0));
        return dto;
    }

    private LocalDateTime getCutoffDate(String period) {
        LocalDateTime now = LocalDateTime.now();
        switch (period.toLowerCase()) {
            case "daily":
                return now.minus(1, ChronoUnit.DAYS);
            case "weekly":
                return now.minus(7, ChronoUnit.DAYS);
            case "monthly":
                return now.minus(30, ChronoUnit.DAYS);
            case "yearly":
                return now.minus(365, ChronoUnit.DAYS);
            default:
                return now.minus(30, ChronoUnit.DAYS);
        }
    }
}