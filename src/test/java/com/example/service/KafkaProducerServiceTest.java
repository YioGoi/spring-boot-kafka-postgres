package com.example.service;

import com.example.model.Order;
import com.example.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaProducerServiceTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private KafkaProducerService kafkaProducerService;

    private User testUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        // Set topics using reflection or provide test properties
        org.springframework.test.util.ReflectionTestUtils.setField(
                kafkaProducerService, "userEventsTopic", "user-events-topic");
        org.springframework.test.util.ReflectionTestUtils.setField(
                kafkaProducerService, "orderEventsTopic", "order-events-topic");

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNumber("ORD-12345678");
        testOrder.setUser(testUser);
        testOrder.setProductName("Laptop");
        testOrder.setQuantity(2);
        testOrder.setPrice(new BigDecimal("1500.00"));
        testOrder.setTotalAmount(new BigDecimal("3000.00"));
        testOrder.setStatus(Order.OrderStatus.PENDING);
    }

    @Test
    void shouldSendUserEventSuccessfully() throws Exception {
        // Given
        String eventJson = "{\"eventType\":\"USER_CREATED\"}";
        when(objectMapper.writeValueAsString(any(Map.class))).thenReturn(eventJson);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When
        kafkaProducerService.sendUserEvent("USER_CREATED", testUser);

        // Then
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        verify(kafkaTemplate).send(topicCaptor.capture(), keyCaptor.capture(), messageCaptor.capture());
        
        assertThat(topicCaptor.getValue()).isEqualTo("user-events-topic");
        assertThat(keyCaptor.getValue()).isEqualTo("1");
        assertThat(messageCaptor.getValue()).isEqualTo(eventJson);
    }

    @Test
    void shouldSendOrderEventSuccessfully() throws Exception {
        // Given
        String eventJson = "{\"eventType\":\"ORDER_CREATED\"}";
        when(objectMapper.writeValueAsString(any(Map.class))).thenReturn(eventJson);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When
        kafkaProducerService.sendOrderEvent("ORDER_CREATED", testOrder);

        // Then
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        verify(kafkaTemplate).send(topicCaptor.capture(), keyCaptor.capture(), messageCaptor.capture());
        
        assertThat(topicCaptor.getValue()).isEqualTo("order-events-topic");
        assertThat(keyCaptor.getValue()).isEqualTo("ORD-12345678");
        assertThat(messageCaptor.getValue()).isEqualTo(eventJson);
    }

    @Test
    void shouldSendCustomMessageSuccessfully() {
        // Given
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When
        kafkaProducerService.sendCustomMessage("custom-topic", "key1", "test message");

        // Then
        verify(kafkaTemplate).send(eq("custom-topic"), eq("key1"), eq("test message"));
    }

    @Test
    void shouldHandleSerializationError() throws Exception {
        // Given
        when(objectMapper.writeValueAsString(any(Map.class)))
                .thenThrow(new com.fasterxml.jackson.core.JsonProcessingException("Serialization error") {});

        // When
        kafkaProducerService.sendUserEvent("USER_CREATED", testUser);

        // Then
        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }
}
