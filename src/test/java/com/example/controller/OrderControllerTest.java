package com.example.controller;

import com.example.dto.OrderRequest;
import com.example.model.Order;
import com.example.model.User;
import com.example.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private User user;
    private Order order;
    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-12345678");
        order.setUser(user);
        order.setProductName("Laptop");
        order.setQuantity(2);
        order.setPrice(new BigDecimal("1500.00"));
        order.setTotalAmount(new BigDecimal("3000.00"));
        order.setStatus(Order.OrderStatus.PENDING);

        orderRequest = new OrderRequest();
        orderRequest.setUserId(1L);
        orderRequest.setProductName("Laptop");
        orderRequest.setQuantity(2);
        orderRequest.setPrice(new BigDecimal("1500.00"));
    }

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        // Given
        when(orderService.createOrder(any(OrderRequest.class))).thenReturn(order);

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.orderNumber", is("ORD-12345678")))
                .andExpect(jsonPath("$.productName", is("Laptop")))
                .andExpect(jsonPath("$.quantity", is(2)))
                .andExpect(jsonPath("$.price", is(1500.00)))
                .andExpect(jsonPath("$.totalAmount", is(3000.00)))
                .andExpect(jsonPath("$.status", is("PENDING")));

        verify(orderService).createOrder(any(OrderRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenOrderRequestIsInvalid() throws Exception {
        // Given
        OrderRequest invalidRequest = new OrderRequest();
        invalidRequest.setUserId(null); // Invalid: null userId

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(OrderRequest.class));
    }

    @Test
    void shouldGetOrderByIdSuccessfully() throws Exception {
        // Given
        when(orderService.getOrderById(1L)).thenReturn(order);

        // When & Then
        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.orderNumber", is("ORD-12345678")))
                .andExpect(jsonPath("$.productName", is("Laptop")));

        verify(orderService).getOrderById(1L);
    }

    @Test
    void shouldGetOrderByOrderNumberSuccessfully() throws Exception {
        // Given
        when(orderService.getOrderByOrderNumber("ORD-12345678")).thenReturn(order);

        // When & Then
        mockMvc.perform(get("/api/orders/order-number/ORD-12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber", is("ORD-12345678")))
                .andExpect(jsonPath("$.productName", is("Laptop")));

        verify(orderService).getOrderByOrderNumber("ORD-12345678");
    }

    @Test
    void shouldGetAllOrdersSuccessfully() throws Exception {
        // Given
        Order order2 = new Order();
        order2.setId(2L);
        order2.setOrderNumber("ORD-87654321");
        order2.setUser(user);
        order2.setProductName("Mouse");

        when(orderService.getAllOrders()).thenReturn(Arrays.asList(order, order2));

        // When & Then
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].orderNumber", is("ORD-12345678")))
                .andExpect(jsonPath("$[1].orderNumber", is("ORD-87654321")));

        verify(orderService).getAllOrders();
    }

    @Test
    void shouldGetOrdersByUserIdSuccessfully() throws Exception {
        // Given
        when(orderService.getOrdersByUserId(1L)).thenReturn(Arrays.asList(order));

        // When & Then
        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].orderNumber", is("ORD-12345678")));

        verify(orderService).getOrdersByUserId(1L);
    }

    @Test
    void shouldUpdateOrderStatusSuccessfully() throws Exception {
        // Given
        order.setStatus(Order.OrderStatus.COMPLETED);
        when(orderService.updateOrderStatus(1L, Order.OrderStatus.COMPLETED)).thenReturn(order);

        // When & Then
        mockMvc.perform(patch("/api/orders/1/status")
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.status", is("COMPLETED")));

        verify(orderService).updateOrderStatus(1L, Order.OrderStatus.COMPLETED);
    }

    @Test
    void shouldDeleteOrderSuccessfully() throws Exception {
        // Given
        doNothing().when(orderService).deleteOrder(1L);

        // When & Then
        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());

        verify(orderService).deleteOrder(1L);
    }
}
