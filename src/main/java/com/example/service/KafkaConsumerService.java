package com.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    @KafkaListener(topics = "${kafka.topics.user-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeUserEvent(String message) {
        log.info("Consumed user event: {}", message);
        
        // Process user event
        // For example: send email, update cache, trigger other workflows, etc.
        try {
            // Add your business logic here
            log.debug("Processing user event: {}", message);
        } catch (Exception e) {
            log.error("Error processing user event", e);
        }
    }

    @KafkaListener(topics = "${kafka.topics.order-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderEvent(String message) {
        log.info("Consumed order event: {}", message);
        
        // Process order event
        // For example: update inventory, send notification, generate invoice, etc.
        try {
            // Add your business logic here
            log.debug("Processing order event: {}", message);
        } catch (Exception e) {
            log.error("Error processing order event", e);
        }
    }
}
