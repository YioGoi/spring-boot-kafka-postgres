package com.example.service;

import com.example.model.Order;
import com.example.model.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.user-events}")
    private String userEventsTopic;

    @Value("${kafka.topics.order-events}")
    private String orderEventsTopic;

    public void sendUserEvent(String eventType, User user) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("timestamp", System.currentTimeMillis());
            event.put("userId", user.getId());
            event.put("username", user.getUsername());
            event.put("email", user.getEmail());
            event.put("fullName", user.getFullName());

            String message = objectMapper.writeValueAsString(event);
            
            kafkaTemplate.send(userEventsTopic, user.getId().toString(), message)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("User event sent successfully: {} for user ID: {}", eventType, user.getId());
                        } else {
                            log.error("Failed to send user event: {} for user ID: {}", eventType, user.getId(), ex);
                        }
                    });
        } catch (JsonProcessingException e) {
            log.error("Error serializing user event", e);
        }
    }

    public void sendOrderEvent(String eventType, Order order) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("timestamp", System.currentTimeMillis());
            event.put("orderId", order.getId());
            event.put("orderNumber", order.getOrderNumber());
            event.put("userId", order.getUser().getId());
            event.put("productName", order.getProductName());
            event.put("quantity", order.getQuantity());
            event.put("price", order.getPrice());
            event.put("totalAmount", order.getTotalAmount());
            event.put("status", order.getStatus().toString());

            String message = objectMapper.writeValueAsString(event);
            
            kafkaTemplate.send(orderEventsTopic, order.getOrderNumber(), message)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Order event sent successfully: {} for order ID: {}", eventType, order.getId());
                        } else {
                            log.error("Failed to send order event: {} for order ID: {}", eventType, order.getId(), ex);
                        }
                    });
        } catch (JsonProcessingException e) {
            log.error("Error serializing order event", e);
        }
    }

    public void sendCustomMessage(String topic, String key, String message) {
        kafkaTemplate.send(topic, key, message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Custom message sent successfully to topic: {}", topic);
                    } else {
                        log.error("Failed to send custom message to topic: {}", topic, ex);
                    }
                });
    }
}
