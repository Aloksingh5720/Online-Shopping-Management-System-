package com.Ecomerce.demo.Repository;

// CategoryRepository.java

import com.Ecomerce.demo.Entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Find category by name
    Optional<Category> findByName(String name);

    // Check if category exists by name
    boolean existsByName(String name);

    // Find categories with product count
    @Query("SELECT c FROM Category c LEFT JOIN c.products p GROUP BY c.id")
    List<Category> findAllWithProductCount();

    // Find active categories (with at least one active product)
    @Query("SELECT DISTINCT c FROM Category c JOIN c.products p WHERE p.active = true")
    List<Category> findActiveCategories();

    // Search categories by name
    List<Category> findByNameContainingIgnoreCase(String name);

    // Find categories with minimum products
    @Query("SELECT c FROM Category c WHERE SIZE(c.products) >= :minProducts")
    List<Category> findCategoriesWithMinProducts(@Param("minProducts") int minProducts);

    // Find top categories by product count
    @Query("SELECT c FROM Category c ORDER BY SIZE(c.products) DESC")
    List<Category> findTopCategories(int limit);
}