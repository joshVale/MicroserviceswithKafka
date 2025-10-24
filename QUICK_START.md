# 🚀 Быстрый старт - Microservices with Kafka

Краткое руководство по запуску и тестированию проекта микросервисов.

## ⚡ Быстрый запуск

### 1. Запуск инфраструктуры
```bash
docker-compose up -d zookeeper kafka postgres-user postgres-order postgres-product postgres-notification
```

### 2. Сборка проекта
```bash
mvn clean install -DskipTests
```

### 3. Запуск сервисов (в отдельных терминалах)
```bash
# Терминал 1
cd user-service && mvn spring-boot:run

# Терминал 2  
cd order-service && mvn spring-boot:run

# Терминал 3
cd product-service && mvn spring-boot:run

# Терминал 4
cd notification-service && mvn spring-boot:run
```

### 4. Автоматическое тестирование
```bash
./test.sh
```

## 🧪 Ручное тестирование

### Создание продукта
```bash
curl -X POST http://localhost:8083/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop", 
    "price": 999.99,
    "stock": 10,
    "category": "Electronics"
  }'
```

### Создание заказа
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "totalAmount": 999.99,
    "orderItems": [
      {
        "productId": 1,
        "quantity": 1,
        "price": 999.99
      }
    ]
  }'
```

### Создание уведомления
```bash
curl -X POST http://localhost:8084/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "type": "ORDER",
    "title": "Order Created",
    "message": "Your order has been created successfully"
  }'
```

## 📊 Проверка статуса

### Порты сервисов
```bash
sudo ss -tlnp | grep -E "808[1-4]"
```

### Kafka топики
```bash
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### Docker контейнеры
```bash
docker-compose ps
```

## 🛑 Остановка

```bash
# Остановка сервисов
docker-compose down

# Полная очистка
docker-compose down -v
```

## 📚 Дополнительно

- **Полная документация**: `README.md`
- **Postman коллекция**: `postman-collection.json`
- **Руководство Postman**: `POSTMAN_GUIDE.md`
- **Скрипт тестирования**: `test.sh`

---

**Готово! 🎉**
