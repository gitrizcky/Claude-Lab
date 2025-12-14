package com.orderservice.service;

import com.orderservice.client.BackendSystemClient;
import com.orderservice.dto.ProvisioningRequest;
import com.orderservice.entity.Order;
import com.orderservice.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderProcessingService {

    private final OrderRepository orderRepository;
    private final BackendSystemClient backendSystemClient;

    public OrderProcessingService(OrderRepository orderRepository, BackendSystemClient backendSystemClient) {
        this.orderRepository = orderRepository;
        this.backendSystemClient = backendSystemClient;
    }

    @Async("taskExecutor")
    @Transactional
    public void processOrderAsync(String orderId) {
        log.info("Starting async processing for order: {}", orderId);

        try {
            Order order = orderRepository.findByOrderId(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

            order.setStatus(Order.OrderStatus.PROCESSING);
            orderRepository.save(order);

            Thread.sleep(1000);

            order.setStatus(Order.OrderStatus.PROVISIONING);
            orderRepository.save(order);

            ProvisioningRequest provisioningRequest = ProvisioningRequest.builder()
                    .orderId(order.getOrderId())
                    .customerId(order.getCustomerId())
                    .productCode(order.getProductCode())
                    .quantity(order.getQuantity())
                    .totalAmount(order.getTotalAmount())
                    .orderDetails(order.getOrderDetails())
                    .build();

            Map<String, BackendSystemClient.ProvisioningResult> results =
                    backendSystemClient.provisionToAllSystems(provisioningRequest);

            updateOrderWithProvisioningResults(order, results);

            log.info("Completed async processing for order: {}", orderId);

        } catch (Exception e) {
            log.error("Error processing order {}: {}", orderId, e.getMessage(), e);
            handleProcessingError(orderId, e);
        }
    }

    private void updateOrderWithProvisioningResults(Order order,
            Map<String, BackendSystemClient.ProvisioningResult> results) {

        long successCount = results.values().stream()
                .filter(BackendSystemClient.ProvisioningResult::isSuccess)
                .count();

        long totalCount = results.size();

        String provisioningStatus = results.entrySet().stream()
                .map(entry -> String.format("%s: %s",
                        entry.getKey(),
                        entry.getValue().isSuccess() ? "SUCCESS" : "FAILED"))
                .collect(Collectors.joining(", "));

        order.setProvisioningStatus(provisioningStatus);
        order.setProcessedAt(LocalDateTime.now());

        if (successCount == totalCount) {
            order.setStatus(Order.OrderStatus.COMPLETED);
        } else if (successCount > 0) {
            order.setStatus(Order.OrderStatus.PARTIALLY_COMPLETED);
        } else {
            order.setStatus(Order.OrderStatus.FAILED);
            String errors = results.entrySet().stream()
                    .filter(entry -> !entry.getValue().isSuccess())
                    .map(entry -> String.format("%s: %s",
                            entry.getKey(),
                            entry.getValue().getErrorMessage()))
                    .collect(Collectors.joining(", "));
            order.setErrorMessage(errors);
        }

        orderRepository.save(order);
    }

    private void handleProcessingError(String orderId, Exception e) {
        try {
            Order order = orderRepository.findByOrderId(orderId).orElse(null);
            if (order != null) {
                order.setStatus(Order.OrderStatus.FAILED);
                order.setErrorMessage(e.getMessage());
                order.setProcessedAt(LocalDateTime.now());
                orderRepository.save(order);
            }
        } catch (Exception ex) {
            log.error("Failed to update order status for failed order {}: {}", orderId, ex.getMessage());
        }
    }
}
