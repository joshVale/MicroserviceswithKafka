# 🏗 Архитектура микросервисов с Kafka

## 📋 Содержание

- [Теория взаимодействия](#теория-взаимодействия)
- [Практические примеры](#практические-примеры)
- [REST vs Kafka](#rest-vs-kafka)
- [Паттерны проектирования](#паттерны-проектирования)
- [Реальные сценарии](#реальные-сценарии)

## 🧠 Теория взаимодействия

### Что такое Kafka?

**Apache Kafka** - это распределенная платформа для потоковой обработки данных, которая работает как:

1. **Message Broker** - посредник между сервисами
2. **Event Store** - хранилище событий
3. **Stream Processing** - обработка потоков данных

### Основные компоненты Kafka:

```
Producer → Topic → Consumer
    ↓        ↓        ↓
  Сервис   Топик   Сервис
```

- **Producer** - отправляет сообщения
- **Topic** - канал для сообщений
- **Consumer** - получает сообщения
- **Broker** - сервер Kafka
- **Partition** - раздел топика для параллелизма

## 🔄 Практические примеры

### Сценарий 1: Создание заказа

```mermaid
sequenceDiagram
    participant Client
    participant OrderService
    participant Kafka
    participant NotificationService
    participant ProductService

    Client->>OrderService: POST /api/orders
    OrderService->>OrderService: Создать заказ
    OrderService->>Kafka: Отправить событие "order-created"
    OrderService->>Client: Вернуть заказ
    
    Kafka->>NotificationService: Событие "order-created"
    NotificationService->>NotificationService: Создать уведомление
    
    Kafka->>ProductService: Событие "order-created"
    ProductService->>ProductService: Обновить склад
```

### Сценарий 2: Обновление статуса заказа

```mermaid
sequenceDiagram
    participant Admin
    participant OrderService
    participant Kafka
    participant NotificationService
    participant UserService

    Admin->>OrderService: PUT /api/orders/1/status
    OrderService->>OrderService: Обновить статус
    OrderService->>Kafka: Отправить событие "order-status-updated"
    OrderService->>Admin: Вернуть обновленный заказ
    
    Kafka->>NotificationService: Событие "order-status-updated"
    NotificationService->>NotificationService: Создать уведомление пользователю
    
    Kafka->>UserService: Событие "order-status-updated"
    UserService->>UserService: Обновить профиль пользователя
```

## 🆚 REST vs Kafka

### REST API (Синхронное взаимодействие)

```bash
# Клиент делает запрос
curl -X POST http://order-service/api/orders

# Order Service делает запрос к Notification Service
curl -X POST http://notification-service/api/notifications

# Order Service делает запрос к Product Service
curl -X PUT http://product-service/api/products/1/stock

# Только после всех запросов возвращает ответ клиенту
```

**Проблемы REST:**
- ❌ Тесная связанность сервисов
- ❌ Каскадные сбои
- ❌ Медленные ответы
- ❌ Сложность масштабирования

### Kafka Events (Асинхронное взаимодействие)

```bash
# Клиент делает запрос
curl -X POST http://order-service/api/orders

# Order Service сразу возвращает ответ
# Одновременно отправляет события в Kafka

# Другие сервисы получают события асинхронно
# Notification Service создает уведомление
# Product Service обновляет склад
```

**Преимущества Kafka:**
- ✅ Слабая связанность
- ✅ Высокая производительность
- ✅ Отказоустойчивость
- ✅ Легкое масштабирование

## 🎯 Паттерны проектирования

### 1. Event Sourcing

**Идея:** Хранить все изменения как последовательность событий

```java
// Вместо обновления записи
user.setEmail("new@email.com");
userRepository.save(user);

// Создаем событие
UserEmailChangedEvent event = new UserEmailChangedEvent(
    userId, 
    oldEmail, 
    "new@email.com"
);
kafkaTemplate.send("user-events", event);
```

### 2. Saga Pattern

**Идея:** Управление распределенными транзакциями через события

```java
// Saga для создания заказа
1. OrderCreated → ProductService (резервировать товар)
2. ProductReserved → PaymentService (списать деньги)
3. PaymentProcessed → OrderService (подтвердить заказ)
4. OrderConfirmed → NotificationService (уведомить пользователя)
```

### 3. CQRS (Command Query Responsibility Segregation)

**Идея:** Разделение команд (запись) и запросов (чтение)

```java
// Command Side (запись)
@PostMapping("/orders")
public OrderDto createOrder(@RequestBody CreateOrderCommand command) {
    // Создаем заказ
    Order order = orderService.createOrder(command);
    
    // Отправляем событие
    kafkaTemplate.send("order-created", order);
    
    return order;
}

// Query Side (чтение)
@GetMapping("/orders")
public List<OrderDto> getOrders() {
    // Читаем из оптимизированного для чтения хранилища
    return orderQueryService.getAllOrders();
}
```

## 🚀 Реальные сценарии

### Сценарий 1: E-commerce платформа

```java
// Пользователь создает заказ
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 2}]
}

// Order Service отправляет события:
kafkaTemplate.send("order-created", orderData);
kafkaTemplate.send("inventory-reserved", inventoryData);
kafkaTemplate.send("payment-requested", paymentData);

// Другие сервисы реагируют:
// - Inventory Service: резервирует товар
// - Payment Service: обрабатывает платеж
// - Notification Service: отправляет уведомление
// - Analytics Service: обновляет статистику
```

### Сценарий 2: Система уведомлений

```java
// Событие: пользователь зарегистрировался
UserRegisteredEvent event = new UserRegisteredEvent(
    userId, 
    email, 
    registrationDate
);

kafkaTemplate.send("user-registered", event);

// Подписчики:
// - Email Service: отправляет приветственное письмо
// - Analytics Service: обновляет метрики
// - Recommendation Service: создает профиль
// - Notification Service: настраивает уведомления
```

## 🔧 Технические детали

### Конфигурация Kafka в нашем проекте

```yaml
# application.yml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      group-id: order-service-group
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
```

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
        kafkaTemplate.send("order-created", order.getId().toString(), convertToDto(order));
        
        return convertToDto(order);
    }
}
```

### Consumer (Получение событий)

```java
@Component
public class OrderEventConsumer {
    
    @KafkaListener(topics = "order-created", groupId = "notification-service-group")
    public void handleOrderCreated(Object orderData) {
        // Создаем уведомление
        NotificationDto notification = new NotificationDto();
        notification.setUserId(extractUserId(orderData));
        notification.setType("ORDER");
        notification.setTitle("Order Created");
        notification.setMessage("Your order has been created successfully");
        
        notificationService.createNotification(notification);
    }
}
```

## 📊 Мониторинг и отладка

### Просмотр событий в Kafka

```bash
# Список топиков
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list

# Просмотр сообщений в топике
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-created \
  --from-beginning

# Информация о топике
docker exec -it kafka kafka-topics \
  --bootstrap-server localhost:9092 \
  --describe \
  --topic order-created
```

### Логирование событий

```java
@KafkaListener(topics = "order-created")
public void handleOrderCreated(Object orderData) {
    log.info("Received order-created event: {}", orderData);
    
    try {
        // Обработка события
        processOrderCreated(orderData);
        log.info("Successfully processed order-created event");
    } catch (Exception e) {
        log.error("Failed to process order-created event", e);
        // Обработка ошибок
    }
}
```

## 🎯 Преимущества и недостатки

### ✅ Преимущества Kafka

1. **Производительность**
   - Высокая пропускная способность
   - Низкая задержка
   - Параллельная обработка

2. **Надежность**
   - Персистентность сообщений
   - Репликация данных
   - Отказоустойчивость

3. **Масштабируемость**
   - Горизонтальное масштабирование
   - Партиционирование
   - Балансировка нагрузки

4. **Гибкость**
   - Множественные подписчики
   - Обработка в реальном времени
   - Интеграция с различными системами

### ❌ Недостатки Kafka

1. **Сложность**
   - Сложная настройка
   - Требует экспертизы
   - Дополнительная инфраструктура

2. **Отладка**
   - Сложнее отлаживать асинхронные процессы
   - Требует мониторинга
   - Проблемы с порядком событий

3. **Консистентность**
   - Eventual consistency
   - Сложность управления состоянием
   - Потенциальные дубликаты

## 🚀 Когда использовать Kafka?

### ✅ Используйте Kafka когда:

- Нужна высокая производительность
- Много подписчиков на события
- Требуется надежность доставки
- Обработка больших объемов данных
- Интеграция с внешними системами

### ❌ Не используйте Kafka когда:

- Простые CRUD операции
- Низкая нагрузка
- Синхронные операции
- Простые интеграции
- Ограниченные ресурсы

## 📚 Заключение

Kafka - это мощный инструмент для построения event-driven архитектуры, который обеспечивает:

- **Слабая связанность** между сервисами
- **Высокую производительность** и масштабируемость
- **Надежность** доставки сообщений
- **Гибкость** в интеграции

В нашем проекте Kafka используется для:
- Уведомлений о создании заказов
- Обновления статусов
- Синхронизации данных между сервисами
- Аналитики и мониторинга

Это позволяет создать отказоустойчивую, масштабируемую систему микросервисов, где каждый сервис может работать независимо и реагировать на события других сервисов.