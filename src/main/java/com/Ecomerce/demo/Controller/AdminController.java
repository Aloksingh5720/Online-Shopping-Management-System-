package com.Ecomerce.demo.Controller;


import com.Ecomerce.demo.Dto.*;
import com.Ecomerce.demo.Service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ➕ ADD PRODUCT
    @PostMapping("/products")
    public ResponseEntity<ProductResponseDto> addProduct(
            @RequestBody ProductRequestDto dto) {
        return ResponseEntity.ok(adminService.addProduct(dto));
    }

    // ✏ UPDATE PRODUCT
    @PutMapping("/products/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequestDto dto) {
        return ResponseEntity.ok(adminService.updateProduct(id, dto));
    }

    // ❌ DELETE PRODUCT
    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    // 📦 VIEW ALL PRODUCTS
    @GetMapping("/products")
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {
        return ResponseEntity.ok(adminService.getAllProducts());
    }

    // 📜 VIEW ALL ORDERS
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    // 🔍 GET SINGLE PRODUCT
    @GetMapping("/products/{id}")
    public ResponseEntity<ProductResponseDto> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getProductById(id));
    }

    // 🔍 FILTER PRODUCTS
    @GetMapping("/products/filter")
    public ResponseEntity<List<ProductResponseDto>> filterProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        return ResponseEntity.ok(adminService.filterProducts(category, minPrice, maxPrice));
    }

    // 🖼️ UPLOAD PRODUCT IMAGES
    @PostMapping("/products/{id}/images")
    public ResponseEntity<String> uploadProductImages(
            @PathVariable Long id,
            @RequestParam("images") List<MultipartFile> files) {
        return ResponseEntity.ok(adminService.uploadProductImages(id, files));
    }

    // 📊 UPDATE STOCK
    @PutMapping("/products/{id}/stock")
    public ResponseEntity<String> updateStock(
            @PathVariable Long id,
            @RequestParam int quantity,
            @RequestParam String operation) {
        return ResponseEntity.ok(adminService.updateStock(id, quantity, operation));
    }

    // ⚠️ LOW STOCK ALERTS
    @GetMapping("/products/low-stock")
    public ResponseEntity<List<ProductResponseDto>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(adminService.getLowStockProducts(threshold));
    }

    // 📝 UPDATE ORDER STATUS
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<String> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(adminService.updateOrderStatus(orderId, status));
    }

    // 🔍 GET SINGLE ORDER
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderResponseDto> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(adminService.getOrderById(orderId));
    }

    // 📈 ORDER ANALYTICS
    @GetMapping("/orders/analytics")
    public ResponseEntity<OrderAnalyticsDto> getOrderAnalytics(
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(adminService.getOrderAnalytics(period));
    }

    // 👥 VIEW ALL USERS
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // 🔒 BLOCK/UNBLOCK USER
    @PutMapping("/users/{userId}/status")
    public ResponseEntity<String> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam boolean active) {
        return ResponseEntity.ok(adminService.updateUserStatus(userId, active));
    }

    // 🏷️ CREATE CATEGORY
    @PostMapping("/categories")
    public ResponseEntity<CategoryResponseDto> createCategory(
            @RequestBody CategoryRequestDto dto) {
        return ResponseEntity.ok(adminService.createCategory(dto));
    }

    // 🏷️ GET ALL CATEGORIES
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponseDto>> getAllCategories() {
        return ResponseEntity.ok(adminService.getAllCategories());
    }

    // 📦 GET PRODUCTS BY CATEGORY (ADMIN VERSION - shows all products)
    @GetMapping("/categories/{categoryId}/products")
    public ResponseEntity<Page<ProductResponseDto>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getProductsByCategory(categoryId, page, size));
    }
}