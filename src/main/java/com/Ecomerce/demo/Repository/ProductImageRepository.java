package com.Ecomerce.demo.Repository;


import com.Ecomerce.demo.Entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    // Find all images for a product
    List<ProductImage> findByProductId(Long productId);

    // Find primary image for a product
    List<ProductImage> findByProductIdAndIsPrimary(Long productId, boolean isPrimary);

    // Delete all images for a product
    void deleteByProductId(Long productId);

    // Find product by image URL
    ProductImage findByImageUrl(String imageUrl);
}