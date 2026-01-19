package com.Ecomerce.demo.Service;

import com.Ecomerce.demo.Dto.*;
import com.Ecomerce.demo.Entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface AdminService {
    ProductResponseDto addProduct(ProductRequestDto dto);
    ProductResponseDto updateProduct(Long productId, ProductRequestDto dto);
    void deleteProduct(Long productId);
    List<ProductResponseDto> getAllProducts();
    List<OrderResponseDto> getAllOrders();
    ProductResponseDto getProductById(Long productId);
    List<ProductResponseDto> filterProducts(String category, Double minPrice, Double maxPrice);
    String uploadProductImages(Long productId, List<MultipartFile> files);
    String updateStock(Long productId, int quantity, String operation);
    List<ProductResponseDto> getLowStockProducts(int threshold);
    String updateOrderStatus(Long orderId, String status);
    OrderResponseDto getOrderById(Long orderId);
    OrderAnalyticsDto getOrderAnalytics(String period);
    List<UserResponseDto> getAllUsers();
    String updateUserStatus(Long userId, boolean active);
    CategoryResponseDto createCategory(CategoryRequestDto dto);
    List<CategoryResponseDto> getAllCategories();

    // FIXED: Change return type from Page<Product> to Page<ProductResponseDto>
    Page<ProductResponseDto> getProductsByCategory(Long categoryId, int page, int size);
}