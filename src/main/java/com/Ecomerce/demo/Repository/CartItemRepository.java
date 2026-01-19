package com.Ecomerce.demo.Repository;


import com.Ecomerce.demo.Entity.Cart;
import com.Ecomerce.demo.Entity.CartItem;
import com.Ecomerce.demo.Entity.Product;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}
