package com.example.demo.Repositories;

import com.example.demo.Entity.OrderEntityItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderEntityItem, Long> {

}
