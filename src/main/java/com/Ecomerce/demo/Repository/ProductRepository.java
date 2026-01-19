package com.Ecomerce.demo.Repository;



import com.Ecomerce.demo.Entity.Category;
import com.Ecomerce.demo.Entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            String name,
            String category,
            Pageable pageable
    );

    // Add this missing method for category filtering
    Page<Product> findByCategoryEntity(Category category, Pageable pageable);

    // Find products by category name
    Page<Product> findByCategory(String category, Pageable pageable);

    // Find active products
    Page<Product> findByActive(boolean active, Pageable pageable);

    // Find products by price range
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.active = true")
    Page<Product> findByPriceRange(@Param("minPrice") Double minPrice,
                                   @Param("maxPrice") Double maxPrice,
                                   Pageable pageable);

    // Find low stock products
    @Query("SELECT p FROM Product p WHERE p.stock <= :threshold AND p.active = true")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    // Find products by multiple categories
    @Query("SELECT p FROM Product p WHERE p.category IN :categories AND p.active = true")
    Page<Product> findByCategories(@Param("categories") List<String> categories,
                                   Pageable pageable);


    @Query("SELECT p FROM Product p WHERE p.categoryEntity = :category AND p.active = :active")
    Page<Product> findByCategoryEntityAndActive(@Param("category") Category category,
                                                @Param("active") boolean active,
                                                Pageable pageable);
}