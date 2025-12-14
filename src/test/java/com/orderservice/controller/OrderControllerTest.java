package com.orderservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderservice.dto.OrderRequest;
import com.orderservice.dto.OrderResponse;
import com.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void createOrder_ValidRequest_ReturnsCreated() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .customerId("CUST-001")
                .productCode("PROD-001")
                .quantity(5)
                .totalAmount(500.0)
                .orderDetails("Test order")
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId("ORD-12345678")
                .customerId("CUST-001")
                .productCode("PROD-001")
                .quantity(5)
                .totalAmount(500.0)
                .status("RECEIVED")
                .message("Order received and is being processed asynchronously")
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.createOrder(any(OrderRequest.class))).thenReturn(response);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value("ORD-12345678"))
                .andExpect(jsonPath("$.customerId").value("CUST-001"))
                .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    void createOrder_InvalidRequest_ReturnsBadRequest() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .customerId("")
                .productCode("PROD-001")
                .quantity(0)
                .build();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
