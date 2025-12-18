package com.example.orderprocessing.service;

import com.example.orderprocessing.config.RabbitMqConfig;
import com.example.orderprocessing.dto.CreateOrderRequest;
import com.example.orderprocessing.dto.event.OrderPlacedEvent;
import com.example.orderprocessing.model.Order;
import com.example.orderprocessing.model.OrderStatus;
import com.example.orderprocessing.repository.OrderRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;


    public OrderService(OrderRepository orderRepository, RabbitTemplate rabbitTemplate) {
        this.orderRepository = orderRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public String createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderId(request.getOrderId());
        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(OffsetDateTime.now());

        orderRepository.save(order);

        OrderPlacedEvent event = new OrderPlacedEvent(
                order.getOrderId(),
                order.getProductName(),
                order.getQuantity()
        );

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.ORDER_EXCHANGE,
                RabbitMqConfig.ORDER_ROUTING_KEY,
                event
        );

        return order.getOrderId();
    }
}

