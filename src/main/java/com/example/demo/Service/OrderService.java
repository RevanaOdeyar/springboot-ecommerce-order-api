package com.example.demo.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.example.demo.Dto.PlaceOrderRequestDTO;
import com.example.demo.Dto.PlaceOrderResponseDTO;
import com.example.demo.Dto.OrderItemRequestDTO;

import com.example.demo.Entity.UserEntity;
import com.example.demo.Entity.ProductEntity;
import com.example.demo.Entity.OrderEntity;
import com.example.demo.Entity.OrderEntityItem;

import com.example.demo.Repositories.UserRepository;
import com.example.demo.Repositories.ProductRepository;
import com.example.demo.Repositories.OrderRepository;
import com.example.demo.Repositories.OrderItemRepository;

@Service
//@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(UserRepository userRepository, ProductRepository productRepository, OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public PlaceOrderResponseDTO placeOrder(PlaceOrderRequestDTO request) {

        // 1. Validate user
        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getActive()) {
            throw new RuntimeException("User is inactive");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order items cannot be empty");
        }

        double totalAmount = 0;
        List<OrderEntityItem> orderItems = new ArrayList<>();

        // 2. Process items
        for (OrderItemRequestDTO item : request.getItems()) {

            ProductEntity product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock");
            }

            double itemAmount = product.getPrice() * item.getQuantity();
            totalAmount += itemAmount;

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);

            OrderEntityItem orderItem = new OrderEntityItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(itemAmount);

            orderItems.add(orderItem);
        }

        // 3. Create order
        OrderEntity order = new OrderEntity();
        order.setUserId(user.getId());
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());

        orderRepository.save(order);

        // 4. Save order items
        for (OrderEntityItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemRepository.save(item);
        }

        // 5. Response
        return new PlaceOrderResponseDTO(
                order.getId(),
                totalAmount,
                "ORDER_PLACED"
        );
    }
}
