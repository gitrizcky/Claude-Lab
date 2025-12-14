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
public class OrderStatusResponse {

    private String orderId;
    private String customerId;
    private String productCode;
    private Integer quantity;
    private Double totalAmount;
    private String status;
    private String provisioningStatus;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime processedAt;

    public static OrderStatusResponse fromOrder(Order order) {
        return OrderStatusResponse.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .productCode(order.getProductCode())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .provisioningStatus(order.getProvisioningStatus())
                .errorMessage(order.getErrorMessage())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .processedAt(order.getProcessedAt())
                .build();
    }
}
