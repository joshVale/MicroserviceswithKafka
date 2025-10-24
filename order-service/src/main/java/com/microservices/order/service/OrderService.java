package com.microservices.order.service;

import com.microservices.order.dto.OrderDto;

import java.util.List;

public interface OrderService {
    OrderDto createOrder(OrderDto orderDto);
    OrderDto getOrderById(Long id);
    List<OrderDto> getOrdersByUserId(Long userId);
    List<OrderDto> getAllOrders();
    OrderDto updateOrderStatus(Long id, String status);
    void deleteOrder(Long id);
}
