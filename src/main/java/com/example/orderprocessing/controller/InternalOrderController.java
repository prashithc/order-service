package com.example.orderprocessing.controller;

import com.example.orderprocessing.dto.OrderStatusUpdateRequest;
import com.example.orderprocessing.model.Order;
import com.example.orderprocessing.model.OrderStatus;
import com.example.orderprocessing.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/orders")
public class InternalOrderController {
    private final OrderRepository orderRepository;

    public InternalOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }


    @PutMapping("/{orderId}/status")
    public ResponseEntity<Void> updateOrderStatus(
            @PathVariable String orderId,
            @RequestBody OrderStatusUpdateRequest request) {

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(OrderStatus.valueOf(request.getStatus()));
        orderRepository.save(order);

        return ResponseEntity.noContent().build();
    }
}
