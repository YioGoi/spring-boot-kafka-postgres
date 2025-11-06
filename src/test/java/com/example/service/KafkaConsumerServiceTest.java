package com.example.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;

@ExtendWith(MockitoExtension.class)
class KafkaConsumerServiceTest {

    @InjectMocks
    private KafkaConsumerService kafkaConsumerService;

    @Test
    void shouldConsumeUserEventSuccessfully() {
        // Given
        String message = "{\"eventType\":\"USER_CREATED\",\"userId\":1}";

        // When & Then
        assertThatCode(() -> kafkaConsumerService.consumeUserEvent(message))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldConsumeOrderEventSuccessfully() {
        // Given
        String message = "{\"eventType\":\"ORDER_CREATED\",\"orderId\":1}";

        // When & Then
        assertThatCode(() -> kafkaConsumerService.consumeOrderEvent(message))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldHandleInvalidJsonInUserEvent() {
        // Given
        String invalidMessage = "invalid-json";

        // When & Then - Should not throw exception, just log error
        assertThatCode(() -> kafkaConsumerService.consumeUserEvent(invalidMessage))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldHandleInvalidJsonInOrderEvent() {
        // Given
        String invalidMessage = "invalid-json";

        // When & Then - Should not throw exception, just log error
        assertThatCode(() -> kafkaConsumerService.consumeOrderEvent(invalidMessage))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldHandleNullMessage() {
        // When & Then
        assertThatCode(() -> kafkaConsumerService.consumeUserEvent(null))
                .doesNotThrowAnyException();
        
        assertThatCode(() -> kafkaConsumerService.consumeOrderEvent(null))
                .doesNotThrowAnyException();
    }
}
