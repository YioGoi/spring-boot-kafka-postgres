package com.example.service;

import com.example.dto.OrderRequest;
import com.example.model.Order;
import com.example.model.User;
import com.example.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserService userService;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @InjectMocks
    private OrderService orderService;

    private OrderRequest orderRequest;
    private User user;
    private Order order;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setFullName("Test User");

        orderRequest = new OrderRequest();
        orderRequest.setUserId(1L);
        orderRequest.setProductName("Laptop");
        orderRequest.setQuantity(2);
        orderRequest.setPrice(new BigDecimal("1500.00"));

        order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-12345678");
        order.setUser(user);
        order.setProductName("Laptop");
        order.setQuantity(2);
        order.setPrice(new BigDecimal("1500.00"));
        order.setTotalAmount(new BigDecimal("3000.00"));
        order.setStatus(Order.OrderStatus.PENDING);
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        // Given
        when(userService.getUserById(1L)).thenReturn(user);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // When
        Order createdOrder = orderService.createOrder(orderRequest);

        // Then
        assertThat(createdOrder).isNotNull();
        assertThat(createdOrder.getId()).isEqualTo(1L);
        assertThat(createdOrder.getProductName()).isEqualTo("Laptop");
        assertThat(createdOrder.getQuantity()).isEqualTo(2);
        assertThat(createdOrder.getPrice()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(createdOrder.getTotalAmount()).isEqualByComparingTo(new BigDecimal("3000.00"));
        assertThat(createdOrder.getStatus()).isEqualTo(Order.OrderStatus.PENDING);

        verify(userService).getUserById(1L);
        verify(orderRepository).save(any(Order.class));
        verify(kafkaProducerService).sendOrderEvent("ORDER_CREATED", order);
    }

    @Test
    void shouldCalculateTotalAmountCorrectly() {
        // Given
        when(userService.getUserById(1L)).thenReturn(user);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            assertThat(savedOrder.getTotalAmount())
                    .isEqualByComparingTo(new BigDecimal("3000.00"));
            return order;
        });

        // When
        orderService.createOrder(orderRequest);

        // Then
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldGetOrderByIdSuccessfully() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // When
        Order foundOrder = orderService.getOrderById(1L);

        // Then
        assertThat(foundOrder).isNotNull();
        assertThat(foundOrder.getId()).isEqualTo(1L);
        assertThat(foundOrder.getOrderNumber()).isEqualTo("ORD-12345678");

        verify(orderRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFoundById() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.getOrderById(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Order not found with ID");

        verify(orderRepository).findById(1L);
    }

    @Test
    void shouldGetOrderByOrderNumberSuccessfully() {
        // Given
        when(orderRepository.findByOrderNumber("ORD-12345678")).thenReturn(Optional.of(order));

        // When
        Order foundOrder = orderService.getOrderByOrderNumber("ORD-12345678");

        // Then
        assertThat(foundOrder).isNotNull();
        assertThat(foundOrder.getOrderNumber()).isEqualTo("ORD-12345678");

        verify(orderRepository).findByOrderNumber("ORD-12345678");
    }

    @Test
    void shouldGetAllOrdersSuccessfully() {
        // Given
        Order order2 = new Order();
        order2.setId(2L);
        order2.setOrderNumber("ORD-87654321");
        order2.setUser(user);

        when(orderRepository.findAll()).thenReturn(Arrays.asList(order, order2));

        // When
        List<Order> orders = orderService.getAllOrders();

        // Then
        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).getOrderNumber()).isEqualTo("ORD-12345678");
        assertThat(orders.get(1).getOrderNumber()).isEqualTo("ORD-87654321");

        verify(orderRepository).findAll();
    }

    @Test
    void shouldGetOrdersByUserIdSuccessfully() {
        // Given
        when(orderRepository.findByUserId(1L)).thenReturn(Arrays.asList(order));

        // When
        List<Order> orders = orderService.getOrdersByUserId(1L);

        // Then
        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getUser().getId()).isEqualTo(1L);

        verify(orderRepository).findByUserId(1L);
    }

    @Test
    void shouldUpdateOrderStatusSuccessfully() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // When
        Order updatedOrder = orderService.updateOrderStatus(1L, Order.OrderStatus.COMPLETED);

        // Then
        assertThat(updatedOrder).isNotNull();
        verify(orderRepository).findById(1L);
        verify(orderRepository).save(order);
        verify(kafkaProducerService).sendOrderEvent("ORDER_STATUS_UPDATED", order);
    }

    @Test
    void shouldDeleteOrderSuccessfully() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doNothing().when(orderRepository).delete(any(Order.class));

        // When
        orderService.deleteOrder(1L);

        // Then
        verify(orderRepository).findById(1L);
        verify(orderRepository).delete(order);
        verify(kafkaProducerService).sendOrderEvent("ORDER_DELETED", order);
    }

    @Test
    void shouldGenerateUniqueOrderNumber() {
        // Given
        when(userService.getUserById(anyLong())).thenReturn(user);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            assertThat(savedOrder.getOrderNumber()).startsWith("ORD-");
            assertThat(savedOrder.getOrderNumber()).hasSize(12); // ORD- + 8 chars
            return savedOrder;
        });

        // When
        orderService.createOrder(orderRequest);

        // Then
        verify(orderRepository).save(any(Order.class));
    }
}
