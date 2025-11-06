package com.example.service;

import com.example.dto.OrderRequest;
import com.example.model.Order;
import com.example.model.User;
import com.example.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final KafkaProducerService kafkaProducerService;

    @Transactional
    public Order createOrder(OrderRequest request) {
        log.info("Creating order for user ID: {}", request.getUserId());

        User user = userService.getUserById(request.getUserId());

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        order.setTotalAmount(request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        order.setStatus(Order.OrderStatus.PENDING);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {} and order number: {}", 
                savedOrder.getId(), savedOrder.getOrderNumber());

        // Send event to Kafka
        kafkaProducerService.sendOrderEvent("ORDER_CREATED", savedOrder);

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        log.info("Fetching order with ID: {}", id);
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Order getOrderByOrderNumber(String orderNumber) {
        log.info("Fetching order with order number: {}", orderNumber);
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with order number: " + orderNumber));
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(Long userId) {
        log.info("Fetching orders for user ID: {}", userId);
        return orderRepository.findByUserId(userId);
    }

    @Transactional
    public Order updateOrderStatus(Long id, Order.OrderStatus status) {
        log.info("Updating order status for ID: {} to {}", id, status);

        Order order = getOrderById(id);
        order.setStatus(status);

        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated successfully for ID: {}", id);

        // Send event to Kafka
        kafkaProducerService.sendOrderEvent("ORDER_STATUS_UPDATED", updatedOrder);

        return updatedOrder;
    }

    @Transactional
    public void deleteOrder(Long id) {
        log.info("Deleting order with ID: {}", id);
        Order order = getOrderById(id);
        orderRepository.delete(order);
        log.info("Order deleted successfully with ID: {}", id);

        // Send event to Kafka
        kafkaProducerService.sendOrderEvent("ORDER_DELETED", order);
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
