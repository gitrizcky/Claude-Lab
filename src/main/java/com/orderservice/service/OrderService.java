package com.orderservice.service;

import com.orderservice.dto.OrderRequest;
import com.orderservice.dto.OrderResponse;
import com.orderservice.dto.OrderStatusResponse;
import com.orderservice.entity.Order;
import com.orderservice.exception.DuplicateOrderException;
import com.orderservice.exception.OrderNotFoundException;
import com.orderservice.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderProcessingService orderProcessingService;

    public OrderService(OrderRepository orderRepository, OrderProcessingService orderProcessingService) {
        this.orderRepository = orderRepository;
        this.orderProcessingService = orderProcessingService;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating new order for customer: {}", request.getCustomerId());

        String orderId = generateOrderId();

        Order order = Order.builder()
                .orderId(orderId)
                .customerId(request.getCustomerId())
                .productCode(request.getProductCode())
                .quantity(request.getQuantity())
                .totalAmount(request.getTotalAmount())
                .orderDetails(request.getOrderDetails())
                .status(Order.OrderStatus.RECEIVED)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order created with ID: {}", orderId);

        orderProcessingService.processOrderAsync(orderId);

        return OrderResponse.fromOrder(savedOrder,
                "Order received and is being processed asynchronously");
    }

    public OrderStatusResponse getOrderStatus(String orderId) {
        log.info("Retrieving status for order: {}", orderId);

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        return OrderStatusResponse.fromOrder(order);
    }

    public List<OrderStatusResponse> getAllOrders() {
        log.info("Retrieving all orders");

        return orderRepository.findAll().stream()
                .map(OrderStatusResponse::fromOrder)
                .collect(Collectors.toList());
    }

    private String generateOrderId() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
