package com.Ecomerce.demo.Service;

import com.Ecomerce.demo.Dto.*;
import org.springframework.data.domain.Page;
import java.util.List;

public interface UserService {
    List<ProductResponseDto> getAllProducts();
    void addToCart(String userEmail, AddToCartRequestDto dto);
    CartResponseDto viewCart(String userEmail);
    void removeFromCart(String userEmail, Long productId);
    void placeOrder(String userEmail);
    List<OrderResponseDto> viewMyOrders(String userEmail);
    void updateCartQuantity(String userEmail, UpdateCartQuantityDto dto);
    void cancelOrder(String userEmail, Long orderId);
    Page<ProductResponseDto> getProducts(int page, int size);
    Page<ProductResponseDto> searchProducts(String keyword, int page, int size);
    ProductResponseDto getProductById(Long productId);
    Page<ProductResponseDto> getProductsByCategory(Long categoryId, int page, int size);
    List<CategoryResponseDto> getAllCategories();
}