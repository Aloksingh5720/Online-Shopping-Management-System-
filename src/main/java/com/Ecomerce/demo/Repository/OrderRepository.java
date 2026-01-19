package com.Ecomerce.demo.Repository;

import com.Ecomerce.demo.Entity.Order;
import com.Ecomerce.demo.Entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);
}

