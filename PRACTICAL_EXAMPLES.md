# 🚀 Практические примеры: REST vs Kafka

## 📋 Содержание

- [Сценарий 1: Создание заказа](#сценарий-1-создание-заказа)
- [Сценарий 2: Обновление статуса](#сценарий-2-обновление-статуса)
- [Сравнение подходов](#сравнение-подходов)
- [Реальные примеры кода](#реальные-примеры-кода)

## 🛒 Сценарий 1: Создание заказа

### REST подход (Синхронный)

```java
// Order Service
@PostMapping("/orders")
public OrderDto createOrder(@RequestBody OrderDto orderDto) {
    // 1. Создаем заказ
    Order order = orderService.createOrder(orderDto);
    
    // 2. Синхронно вызываем Notification Service
    try {
        NotificationDto notification = new NotificationDto();
        notification.setUserId(order.getUserId());
        notification.setType("ORDER");
        notification.setTitle("Order Created");
        notification.setMessage("Your order has been created successfully");
        
        // HTTP запрос к Notification Service
        restTemplate.postForObject(
            "http://notification-service/api/notifications", 
            notification, 
            NotificationDto.class
        );
    } catch (Exception e) {
        log.error("Failed to create notification", e);
        // Что делать? Откатить заказ?
    }
    
    // 3. Синхронно вызываем Product Service
    try {
        for (OrderItem item : order.getOrderItems()) {
            // HTTP запрос к Product Service
            restTemplate.put(
                "http://product-service/api/products/{id}/stock?stock={stock}",
                item.getProductId(),
                getCurrentStock(item.getProductId()) - item.getQuantity()
            );
        }
    } catch (Exception e) {
        log.error("Failed to update stock", e);
        // Что делать? Откатить заказ?
    }
    
    return convertToDto(order);
}
```

**Проблемы REST подхода:**
- ❌ Если Notification Service недоступен - заказ не создается
- ❌ Если Product Service медленный - клиент ждет
- ❌ Каскадные сбои - один сервис ломает всю цепочку
- ❌ Сложность отката транзакций

### Kafka подход (Асинхронный)

```java
// Order Service
@PostMapping("/orders")
public OrderDto createOrder(@RequestBody OrderDto orderDto) {
    // 1. Создаем заказ
    Order order = orderService.createOrder(orderDto);
    
    // 2. Отправляем событие в Kafka (быстро и надежно)
    OrderCreatedEvent event = new OrderCreatedEvent(
        order.getId(),
        order.getUserId(),
        order.getTotalAmount(),
        order.getOrderItems()
    );
    
    kafkaTemplate.send("order-created", order.getId().toString(), event);
    log.info("Order created and event sent: {}", order.getId());
    
    // 3. Сразу возвращаем ответ клиенту
    return convertToDto(order);
}

// Notification Service (Consumer)
@KafkaListener(topics = "order-created", groupId = "notification-service-group")
public void handleOrderCreated(OrderCreatedEvent event) {
    log.info("Received order-created event: {}", event);
    
    try {
        NotificationDto notification = new NotificationDto();
        notification.setUserId(event.getUserId());
        notification.setType("ORDER");
        notification.setTitle("Order Created");
        notification.setMessage("Your order has been created successfully");
        
        notificationService.createNotification(notification);
        log.info("Notification created for order: {}", event.getOrderId());
    } catch (Exception e) {
        log.error("Failed to create notification for order: {}", event.getOrderId(), e);
        // Kafka автоматически повторит обработку
    }
}

// Product Service (Consumer)
@KafkaListener(topics = "order-created", groupId = "product-service-group")
public void handleOrderCreated(OrderCreatedEvent event) {
    log.info("Received order-created event: {}", event);
    
    try {
        for (OrderItemDto item : event.getOrderItems()) {
            productService.updateStock(
                item.getProductId(), 
                getCurrentStock(item.getProductId()) - item.getQuantity()
            );
        }
        log.info("Stock updated for order: {}", event.getOrderId());
    } catch (Exception e) {
        log.error("Failed to update stock for order: {}", event.getOrderId(), e);
        // Kafka автоматически повторит обработку
    }
}
```

**Преимущества Kafka подхода:**
- ✅ Клиент получает ответ мгновенно
- ✅ Если Notification Service недоступен - заказ все равно создается
- ✅ Kafka гарантирует доставку сообщений
- ✅ Автоматические повторы при ошибках
- ✅ Независимое масштабирование сервисов

## 🔄 Сценарий 2: Обновление статуса заказа

### REST подход

```java
// Order Service
@PutMapping("/orders/{id}/status")
public OrderDto updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
    // 1. Обновляем статус заказа
    Order order = orderService.updateOrderStatus(id, status);
    
    // 2. Уведомляем пользователя
    try {
        UserDto user = restTemplate.getForObject(
            "http://user-service/api/users/" + order.getUserId(), 
            UserDto.class
        );
        
        NotificationDto notification = new NotificationDto();
        notification.setUserId(order.getUserId());
        notification.setType("ORDER");
        notification.setTitle("Order Status Updated");
        notification.setMessage("Your order status has been updated to " + status);
        
        restTemplate.postForObject(
            "http://notification-service/api/notifications", 
            notification, 
            NotificationDto.class
        );
    } catch (Exception e) {
        log.error("Failed to notify user", e);
    }
    
    // 3. Обновляем аналитику
    try {
        AnalyticsDto analytics = new AnalyticsDto();
        analytics.setOrderId(id);
        analytics.setStatus(status);
        analytics.setTimestamp(LocalDateTime.now());
        
        restTemplate.postForObject(
            "http://analytics-service/api/events", 
            analytics, 
            AnalyticsDto.class
        );
    } catch (Exception e) {
        log.error("Failed to update analytics", e);
    }
    
    return convertToDto(order);
}
```

### Kafka подход

```java
// Order Service
@PutMapping("/orders/{id}/status")
public OrderDto updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
    // 1. Обновляем статус заказа
    Order order = orderService.updateOrderStatus(id, status);
    
    // 2. Отправляем событие
    OrderStatusUpdatedEvent event = new OrderStatusUpdatedEvent(
        id,
        order.getUserId(),
        status,
        LocalDateTime.now()
    );
    
    kafkaTemplate.send("order-status-updated", id.toString(), event);
    log.info("Order status updated and event sent: {}", id);
    
    return convertToDto(order);
}

// Notification Service
@KafkaListener(topics = "order-status-updated", groupId = "notification-service-group")
public void handleOrderStatusUpdated(OrderStatusUpdatedEvent event) {
    log.info("Received order-status-updated event: {}", event);
    
    NotificationDto notification = new NotificationDto();
    notification.setUserId(event.getUserId());
    notification.setType("ORDER");
    notification.setTitle("Order Status Updated");
    notification.setMessage("Your order status has been updated to " + event.getStatus());
    
    notificationService.createNotification(notification);
}

// Analytics Service
@KafkaListener(topics = "order-status-updated", groupId = "analytics-service-group")
public void handleOrderStatusUpdated(OrderStatusUpdatedEvent event) {
    log.info("Received order-status-updated event: {}", event);
    
    AnalyticsDto analytics = new AnalyticsDto();
    analytics.setOrderId(event.getOrderId());
    analytics.setStatus(event.getStatus());
    analytics.setTimestamp(event.getTimestamp());
    
    analyticsService.recordEvent(analytics);
}
```

## 📊 Сравнение подходов

### Время ответа

```bash
# REST подход
POST /api/orders
├── Create Order: 50ms
├── Call Notification Service: 200ms
├── Call Product Service: 150ms
├── Call Analytics Service: 100ms
└── Total: 500ms

# Kafka подход
POST /api/orders
├── Create Order: 50ms
├── Send to Kafka: 10ms
└── Total: 60ms (в 8 раз быстрее!)
```

### Надежность

```bash
# REST подход
Order Service → Notification Service (FAILED)
└── Весь заказ не создается

# Kafka подход
Order Service → Kafka → Notification Service (FAILED)
├── Заказ создается
├── Kafka сохраняет событие
└── Notification Service обработает позже
```

### Масштабируемость

```bash
# REST подход
1 Order Service → 1 Notification Service
└── Ограничено производительностью Notification Service

# Kafka подход
1 Order Service → Kafka → N Notification Services
└── Можно добавить сколько угодно подписчиков
```

## 🔧 Реальные примеры кода

### Producer (Отправка событий)

```java
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    
    public OrderDto createOrder(OrderDto orderDto) {
        // Создаем заказ
        Order order = orderRepository.save(convertToEntity(orderDto));
        
        // Отправляем событие
        OrderCreatedEvent event = new OrderCreatedEvent(
            order.getId(),
            order.getUserId(),
            order.getTotalAmount(),
            order.getOrderItems()
        );
        
        kafkaTemplate.send("order-created", order.getId().toString(), event);
        log.info("Order created with ID: {} and event sent", order.getId());
        
        return convertToDto(order);
    }
}
```

### Consumer (Получение событий)

```java
@Component
public class OrderEventConsumer {
    
    @Autowired
    private NotificationService notificationService;
    
    @KafkaListener(topics = "order-created", groupId = "notification-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received order-created event: {}", event);
        
        try {
            // Создаем уведомление
            NotificationDto notification = new NotificationDto();
            notification.setUserId(event.getUserId());
            notification.setType("ORDER");
            notification.setTitle("Order Created");
            notification.setMessage("Your order has been created successfully");
            
            notificationService.createNotification(notification);
            log.info("Notification created for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Failed to create notification for order: {}", event.getOrderId(), e);
            throw e; // Kafka повторит обработку
        }
    }
}
```

### Event DTO

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {
    private Long orderId;
    private Long userId;
    private BigDecimal totalAmount;
    private List<OrderItemDto> orderItems;
    private LocalDateTime createdAt;
}
```

## 🎯 Когда использовать что?

### ✅ Используйте REST когда:

- Простые CRUD операции
- Нужен немедленный ответ
- Синхронная обработка
- Простые интеграции
- Низкая нагрузка

### ✅ Используйте Kafka когда:

- Сложные бизнес-процессы
- Множественные подписчики
- Высокая нагрузка
- Требуется надежность
- Асинхронная обработка

## 🚀 Заключение

Kafka обеспечивает:

1. **Производительность** - быстрые ответы клиентам
2. **Надежность** - гарантированная доставка
3. **Масштабируемость** - независимое масштабирование
4. **Гибкость** - легко добавлять новых подписчиков

В нашем проекте Kafka используется для:
- Уведомлений о заказах
- Обновления складских остатков
- Аналитики и мониторинга
- Синхронизации данных

Это позволяет создать отказоустойчивую систему, где каждый сервис может работать независимо и реагировать на события других сервисов.
