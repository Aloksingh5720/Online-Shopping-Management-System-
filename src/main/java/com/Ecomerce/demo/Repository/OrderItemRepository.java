package com.Ecomerce.demo.Repository;


import com.Ecomerce.demo.Entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}

