package com.microservices.order.service.impl;

import com.microservices.order.dto.OrderDto;
import com.microservices.order.dto.OrderItemDto;
import com.microservices.order.model.Order;
import com.microservices.order.model.OrderItem;
import com.microservices.order.repository.OrderRepository;
import com.microservices.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Override
    public OrderDto createOrder(OrderDto orderDto) {
        Order order = new Order();
        order.setUserId(orderDto.getUserId());
        order.setStatus("PENDING");
        order.setTotalAmount(orderDto.getTotalAmount());
        order.setCreatedAt(LocalDateTime.now());
        
        // Create order items
        if (orderDto.getOrderItems() != null) {
            List<OrderItem> orderItems = orderDto.getOrderItems().stream()
                    .map(itemDto -> {
                        OrderItem item = new OrderItem();
                        item.setProductId(itemDto.getProductId());
                        item.setQuantity(itemDto.getQuantity());
                        item.setPrice(itemDto.getPrice());
                        item.setOrder(order);
                        return item;
                    })
                    .collect(Collectors.toList());
            order.setOrderItems(orderItems);
        }
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order created with ID: {}", savedOrder.getId());
        
        // Send event to Kafka
        kafkaTemplate.send("order-created", savedOrder.getId().toString(), convertToDto(savedOrder));
        
        return convertToDto(savedOrder);
    }
    
    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        return convertToDto(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public OrderDto updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        
        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated to {} for order ID: {}", status, updatedOrder.getId());
        
        // Send event to Kafka
        kafkaTemplate.send("order-status-updated", updatedOrder.getId().toString(), convertToDto(updatedOrder));
        
        return convertToDto(updatedOrder);
    }
    
    @Override
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        orderRepository.delete(order);
        log.info("Order deleted with ID: {}", id);
        
        // Send event to Kafka
        kafkaTemplate.send("order-deleted", id.toString(), id);
    }
    
    private OrderDto convertToDto(Order order) {
        List<OrderItemDto> orderItemDtos = null;
        if (order.getOrderItems() != null) {
            orderItemDtos = order.getOrderItems().stream()
                    .map(item -> new OrderItemDto(
                            item.getId(),
                            item.getProductId(),
                            item.getQuantity(),
                            item.getPrice()
                    ))
                    .collect(Collectors.toList());
        }
        
        return new OrderDto(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                orderItemDtos
        );
    }
}
