# 🔄 Как работают микросервисы с Kafka

## 🎯 Простое объяснение

Представьте, что у вас есть ресторан с несколькими отделами:

### 🍽 REST API = Прямые звонки
```
Клиент → Официант → Повар → Кассир → Официант → Клиент
```
- Официант ждет, пока повар приготовит
- Официант ждет, пока кассир посчитает
- Только потом возвращается к клиенту
- Если повар занят - клиент ждет

### 📢 Kafka = Доска объявлений
```
Клиент → Официант → Доска объявлений
                    ↓
            Повар, Кассир, Уборщик читают и работают
```
- Официант сразу возвращается к клиенту
- Повар, кассир, уборщик работают параллельно
- Если кто-то занят - остальные продолжают работать

## 🏗 Архитектура в нашем проекте

### Что происходит при создании заказа:

```mermaid
graph TD
    A[Клиент] -->|POST /api/orders| B[Order Service]
    B -->|Создает заказ| C[База данных заказов]
    B -->|Отправляет событие| D[Kafka Topic: order-created]
    B -->|Возвращает ответ| A
    
    D -->|Событие| E[Notification Service]
    D -->|Событие| F[Product Service]
    D -->|Событие| G[Analytics Service]
    
    E -->|Создает уведомление| H[База уведомлений]
    F -->|Обновляет склад| I[База продуктов]
    G -->|Записывает аналитику| J[База аналитики]
```

### Реальный код из нашего проекта:

#### 1. Order Service (Producer)
```java
// Когда создается заказ
public OrderDto createOrder(OrderDto orderDto) {
    // 1. Сохраняем заказ в базу
    Order savedOrder = orderRepository.save(order);
    
    // 2. Отправляем событие в Kafka
    kafkaTemplate.send("order-created", savedOrder.getId().toString(), convertToDto(savedOrder));
    
    // 3. Сразу возвращаем ответ клиенту
    return convertToDto(savedOrder);
}
```

#### 2. Notification Service (Consumer)
```java
// Слушаем события о создании заказов
@KafkaListener(topics = "order-created", groupId = "notification-service-group")
public void handleOrderCreated(Object orderData) {
    // Создаем уведомление для пользователя
    NotificationDto notification = new NotificationDto();
    notification.setUserId(1L);
    notification.setType("ORDER");
    notification.setTitle("Order Created");
    notification.setMessage("Your order has been created successfully");
    
    notificationService.createNotification(notification);
}
```

## 📊 Сравнение REST vs Kafka

### REST API (Синхронный)
```bash
# Клиент делает запрос
curl -X POST http://localhost:8082/api/orders

# Order Service делает запросы к другим сервисам
curl -X POST http://localhost:8084/api/notifications  # 200ms
curl -X PUT http://localhost:8083/api/products/1/stock  # 150ms
curl -X POST http://localhost:8085/api/analytics  # 100ms

# Общее время: 450ms + время создания заказа
```

### Kafka Events (Асинхронный)
```bash
# Клиент делает запрос
curl -X POST http://localhost:8082/api/orders

# Order Service сразу возвращает ответ (50ms)
# Одновременно отправляет события в Kafka

# Другие сервисы получают события асинхронно
# Notification Service: создает уведомление
# Product Service: обновляет склад
# Analytics Service: записывает аналитику
```

## 🔍 Что мы видим в логах

### События в Kafka:
```json
{
  "id": 1,
  "userId": 1,
  "status": "PENDING",
  "totalAmount": 999.99,
  "createdAt": [2025,10,24,14,40,33,875457516],
  "orderItems": [
    {
      "id": 1,
      "productId": 1,
      "quantity": 1,
      "price": 999.99
    }
  ]
}
```

### Логи сервисов:
```
Order Service: Order created with ID: 1
Order Service: Event sent to Kafka
Notification Service: Received order-created event
Notification Service: Notification created for order: 1
Product Service: Received order-created event
Product Service: Stock updated for order: 1
```

## 🎯 Ключевые отличия

### REST API
- **Синхронный**: ждем ответа от каждого сервиса
- **Тесная связанность**: если один сервис сломан - все сломано
- **Медленно**: время = сумма всех запросов
- **Сложно масштабировать**: нужно масштабировать все сервисы

### Kafka Events
- **Асинхронный**: не ждем ответа от других сервисов
- **Слабая связанность**: сервисы работают независимо
- **Быстро**: время = время создания заказа
- **Легко масштабировать**: можно масштабировать каждый сервис отдельно

## 🚀 Практические преимущества

### 1. Производительность
```bash
# REST: 500ms (все сервисы последовательно)
# Kafka: 50ms (только создание заказа)
```

### 2. Надежность
```bash
# REST: Если Notification Service сломан - заказ не создается
# Kafka: Заказ создается, уведомление придет позже
```

### 3. Масштабируемость
```bash
# REST: 1 Order Service → 1 Notification Service
# Kafka: 1 Order Service → Kafka → N Notification Services
```

### 4. Гибкость
```bash
# REST: Нужно изменять код Order Service для новых интеграций
# Kafka: Просто добавляем нового подписчика
```

## 🔧 Как это работает в нашем проекте

### 1. Создание заказа
```bash
# Клиент
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "totalAmount": 999.99, "orderItems": [...]}'

# Результат
{
  "id": 1,
  "userId": 1,
  "status": "PENDING",
  "totalAmount": 999.99,
  "createdAt": "2025-10-24T14:40:33.875457516"
}
```

### 2. События в Kafka
```bash
# Просмотр событий
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-created \
  --from-beginning
```

### 3. Автоматические уведомления
```bash
# Notification Service автоматически создает уведомления
curl -X GET http://localhost:8084/api/notifications

# Результат
[
  {
    "id": 1,
    "userId": 1,
    "type": "ORDER",
    "title": "Order Created",
    "message": "Your order has been created successfully",
    "status": "PENDING"
  }
]
```

## 🎯 Заключение

Kafka в микросервисах - это как **доска объявлений** в офисе:

- **REST** = ходить к каждому сотруднику лично
- **Kafka** = повесить объявление на доску, все прочитают когда смогут

### Преимущества Kafka:
- ✅ **Быстро**: клиент не ждет
- ✅ **Надежно**: события не теряются
- ✅ **Масштабируемо**: можно добавить много подписчиков
- ✅ **Гибко**: легко добавлять новые интеграции

### В нашем проекте Kafka используется для:
- 🛒 Создания заказов → уведомления пользователям
- 📦 Обновления статусов → уведомления об изменениях
- 📊 Аналитики → запись событий для отчетов
- 🔄 Синхронизации → обновление данных между сервисами

Это позволяет создать **отказоустойчивую**, **быструю** и **масштабируемую** систему микросервисов! 🚀
