package com.Ecomerce.demo.Controller;

import com.Ecomerce.demo.Dto.*;
import com.Ecomerce.demo.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@PreAuthorize("hasRole('USER')")
public class UserController {

    @Autowired
    private UserService userService;

    private String getUserEmail() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }

    // ✅ PRODUCTS BY CATEGORY - ADD THIS ENDPOINT
    @GetMapping("/products/category/{categoryId}")
    public ResponseEntity<Page<ProductResponseDto>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.getProductsByCategory(categoryId, page, size));
    }

    // ✅ CATEGORIES - ADD THIS ENDPOINT
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponseDto>> getCategories() {
        return ResponseEntity.ok(userService.getAllCategories());
    }

    // ✅ PRODUCTS (PAGINATED ONLY)
    @GetMapping("/products")
    public ResponseEntity<Page<ProductResponseDto>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.getProducts(page, size));
    }

    // ADD TO CART
    @PostMapping("/cart/add")
    public ResponseEntity<String> addToCart(@RequestBody AddToCartRequestDto dto) {
        userService.addToCart(getUserEmail(), dto);
        return ResponseEntity.ok("Item added to cart");
    }

    // VIEW CART
    @GetMapping("/cart")
    public ResponseEntity<CartResponseDto> viewCart() {
        return ResponseEntity.ok(userService.viewCart(getUserEmail()));
    }

    // PLACE ORDER
    @PostMapping("/orders/place")
    public ResponseEntity<String> placeOrder() {
        userService.placeOrder(getUserEmail());
        return ResponseEntity.ok("Order placed successfully");
    }

    // VIEW ORDERS
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponseDto>> myOrders() {
        return ResponseEntity.ok(userService.viewMyOrders(getUserEmail()));
    }

    // REMOVE FROM CART
    @DeleteMapping("/cart/remove/{productId}")
    public ResponseEntity<String> removeFromCart(@PathVariable Long productId) {
        userService.removeFromCart(getUserEmail(), productId);
        return ResponseEntity.ok("Item removed from cart");
    }

    // UPDATE CART QUANTITY
    @PutMapping("/cart/update")
    public ResponseEntity<String> updateCartQuantity(
            @RequestBody UpdateCartQuantityDto dto) {
        userService.updateCartQuantity(getUserEmail(), dto);
        return ResponseEntity.ok("Cart quantity updated successfully");
    }

    // CANCEL ORDER
    @PutMapping("/orders/{orderId}/cancel")
    public ResponseEntity<String> cancelOrder(@PathVariable Long orderId) {
        userService.cancelOrder(getUserEmail(), orderId);
        return ResponseEntity.ok("Order cancelled successfully");
    }

    @GetMapping("/products/search")
    public ResponseEntity<Page<ProductResponseDto>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.searchProducts(keyword, page, size));
    }

    // PRODUCT PROFILE (DETAIL PAGE)
    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductResponseDto> getProductProfile(
            @PathVariable Long productId) {
        return ResponseEntity.ok(userService.getProductById(productId));
    }
}