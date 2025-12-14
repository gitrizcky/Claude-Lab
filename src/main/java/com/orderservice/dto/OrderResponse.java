package com.orderservice.dto;

import com.orderservice.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private String orderId;
    private String customerId;
    private String productCode;
    private Integer quantity;
    private Double totalAmount;
    private String status;
    private String message;
    private LocalDateTime createdAt;

    public static OrderResponse fromOrder(Order order, String message) {
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .productCode(order.getProductCode())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .message(message)
                .createdAt(order.getCreatedAt())
                .build();
    }
}
