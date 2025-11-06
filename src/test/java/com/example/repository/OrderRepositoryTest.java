package com.example.repository;

import com.example.model.Order;
import com.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    private User testUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser = entityManager.persist(testUser);

        testOrder = new Order();
        testOrder.setOrderNumber("ORD-12345678");
        testOrder.setUser(testUser);
        testOrder.setProductName("Laptop");
        testOrder.setQuantity(2);
        testOrder.setPrice(new BigDecimal("1500.00"));
        testOrder.setTotalAmount(new BigDecimal("3000.00"));
        testOrder.setStatus(Order.OrderStatus.PENDING);
    }

    @Test
    void shouldSaveOrder() {
        // When
        Order savedOrder = orderRepository.save(testOrder);

        // Then
        assertThat(savedOrder).isNotNull();
        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getOrderNumber()).isEqualTo("ORD-12345678");
        assertThat(savedOrder.getProductName()).isEqualTo("Laptop");
        assertThat(savedOrder.getQuantity()).isEqualTo(2);
        assertThat(savedOrder.getPrice()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(savedOrder.getTotalAmount()).isEqualByComparingTo(new BigDecimal("3000.00"));
        assertThat(savedOrder.getStatus()).isEqualTo(Order.OrderStatus.PENDING);
        assertThat(savedOrder.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindOrdersByUser() {
        // Given
        entityManager.persist(testOrder);
        entityManager.flush();

        // When
        List<Order> orders = orderRepository.findByUser(testUser);

        // Then
        assertThat(orders).isNotEmpty();
        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getUser().getId()).isEqualTo(testUser.getId());
    }

    @Test
    void shouldFindOrdersByUserId() {
        // Given
        entityManager.persist(testOrder);
        entityManager.flush();

        // When
        List<Order> orders = orderRepository.findByUserId(testUser.getId());

        // Then
        assertThat(orders).isNotEmpty();
        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getUser().getId()).isEqualTo(testUser.getId());
    }

    @Test
    void shouldFindOrderByOrderNumber() {
        // Given
        entityManager.persist(testOrder);
        entityManager.flush();

        // When
        Optional<Order> found = orderRepository.findByOrderNumber("ORD-12345678");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getOrderNumber()).isEqualTo("ORD-12345678");
    }

    @Test
    void shouldFindOrdersByStatus() {
        // Given
        entityManager.persist(testOrder);
        
        Order completedOrder = new Order();
        completedOrder.setOrderNumber("ORD-87654321");
        completedOrder.setUser(testUser);
        completedOrder.setProductName("Mouse");
        completedOrder.setQuantity(1);
        completedOrder.setPrice(new BigDecimal("50.00"));
        completedOrder.setTotalAmount(new BigDecimal("50.00"));
        completedOrder.setStatus(Order.OrderStatus.COMPLETED);
        entityManager.persist(completedOrder);
        entityManager.flush();

        // When
        List<Order> pendingOrders = orderRepository.findByStatus(Order.OrderStatus.PENDING);
        List<Order> completedOrders = orderRepository.findByStatus(Order.OrderStatus.COMPLETED);

        // Then
        assertThat(pendingOrders).hasSize(1);
        assertThat(pendingOrders.get(0).getStatus()).isEqualTo(Order.OrderStatus.PENDING);
        
        assertThat(completedOrders).hasSize(1);
        assertThat(completedOrders.get(0).getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
    }

    @Test
    void shouldDeleteOrder() {
        // Given
        Order savedOrder = entityManager.persist(testOrder);
        entityManager.flush();

        // When
        orderRepository.delete(savedOrder);
        Optional<Order> found = orderRepository.findById(savedOrder.getId());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldUpdateOrderStatus() {
        // Given
        Order savedOrder = entityManager.persist(testOrder);
        entityManager.flush();

        // When
        savedOrder.setStatus(Order.OrderStatus.COMPLETED);
        Order updatedOrder = orderRepository.save(savedOrder);

        // Then
        assertThat(updatedOrder.getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
        assertThat(updatedOrder.getUpdatedAt()).isNotNull();
    }
}
