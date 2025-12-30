package com.example.demo.Controller;

import com.example.demo.Dto.PlaceOrderRequestDTO;
import com.example.demo.Dto.PlaceOrderResponseDTO;
import com.example.demo.Service.OrderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")

public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public PlaceOrderResponseDTO placeOrder(
            @RequestBody PlaceOrderRequestDTO request) {
        return orderService.placeOrder(request);
    }
}
