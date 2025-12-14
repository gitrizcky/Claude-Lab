package com.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProvisioningRequest {

    private String orderId;
    private String customerId;
    private String productCode;
    private Integer quantity;
    private Double totalAmount;
    private String orderDetails;
}
