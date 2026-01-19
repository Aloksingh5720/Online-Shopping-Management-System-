package com.Ecomerce.demo.Repository;


import com.Ecomerce.demo.Entity.Cart;
import com.Ecomerce.demo.Entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser(User user);
}
