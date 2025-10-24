package com.microservices.notification.consumer;

import com.microservices.notification.dto.NotificationDto;
import com.microservices.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {
    
    private final NotificationService notificationService;
    
    @KafkaListener(topics = "order-created", groupId = "notification-service-group")
    public void handleOrderCreated(Object orderData) {
        log.info("Received order-created event: {}", orderData);
        
        // Create notification for order creation
        NotificationDto notification = new NotificationDto();
        notification.setUserId(1L); // This should be extracted from order data
        notification.setType("ORDER");
        notification.setTitle("Order Created");
        notification.setMessage("Your order has been created successfully");
        
        notificationService.createNotification(notification);
    }
    
    @KafkaListener(topics = "order-status-updated", groupId = "notification-service-group")
    public void handleOrderStatusUpdated(Object orderData) {
        log.info("Received order-status-updated event: {}", orderData);
        
        // Create notification for order status update
        NotificationDto notification = new NotificationDto();
        notification.setUserId(1L); // This should be extracted from order data
        notification.setType("ORDER");
        notification.setTitle("Order Status Updated");
        notification.setMessage("Your order status has been updated");
        
        notificationService.createNotification(notification);
    }
}
