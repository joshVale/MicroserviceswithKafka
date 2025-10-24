# 🚀 Microservices with Apache Kafka

Полнофункциональный проект микросервисов с использованием Apache Kafka для межсервисного взаимодействия.

## 📋 Содержание

- [Архитектура](#архитектура)
- [Технологии](#технологии)
- [Предварительные требования](#предварительные-требования)
- [Установка и настройка](#установка-и-настройка)
- [Запуск проекта](#запуск-проекта)
- [Тестирование](#тестирование)
- [API Endpoints](#api-endpoints)
- [Kafka Events](#kafka-events)
- [Мониторинг](#мониторинг)
- [Устранение неполадок](#устранение-неполадок)

## 🏗 Архитектура

Проект состоит из 4 микросервисов:

| Сервис | Порт | Описание | База данных |
|--------|------|----------|--------------|
| **User Service** | 8081 | Управление пользователями | userdb (5436) |
| **Order Service** | 8082 | Управление заказами | orderdb (5437) |
| **Product Service** | 8083 | Управление продуктами | productdb (5438) |
| **Notification Service** | 8084 | Управление уведомлениями | notificationdb (5439) |

## 🛠 Технологии

- **Spring Boot 3.2.0** - основной фреймворк
- **Apache Kafka 7.4.0** - брокер сообщений
- **PostgreSQL 15** - база данных
- **Docker & Docker Compose** - контейнеризация
- **Lombok** - упрощение кода
- **JPA/Hibernate** - ORM
- **Maven** - управление зависимостями

## 📋 Предварительные требования

### Обязательные компоненты:

1. **Java 17+**
   ```bash
   java -version
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **Docker & Docker Compose**
   ```bash
   docker --version
   docker-compose --version
   ```

4. **Git**
   ```bash
   git --version
   ```

### Опциональные инструменты:

- **Postman** или **curl** для тестирования API
- **Kafka UI** для мониторинга Kafka
- **pgAdmin** для управления PostgreSQL

## 🚀 Установка и настройка

### 1. Клонирование проекта

```bash
git clone <repository-url>
cd MicroserviceswithKafka
```

### 2. Проверка структуры проекта

```bash
ls -la
```

Должна быть следующая структура:
```
MicroserviceswithKafka/
├── docker-compose.yml
├── pom.xml
├── start.sh
├── stop.sh
├── user-service/
├── order-service/
├── product-service/
└── notification-service/
```

### 3. Сборка проекта

```bash
mvn clean install -DskipTests
```

## 🏃‍♂️ Запуск проекта

### Способ 1: Автоматический запуск (рекомендуется)

```bash
# Сделать скрипт исполняемым
chmod +x start.sh

# Запустить все сервисы
./start.sh
```

### Способ 2: Пошаговый запуск

#### Шаг 1: Запуск инфраструктуры

```bash
# Запуск Kafka, Zookeeper и PostgreSQL
docker-compose up -d zookeeper kafka postgres-user postgres-order postgres-product postgres-notification
```

#### Шаг 2: Проверка инфраструктуры

```bash
# Проверка статуса контейнеров
docker-compose ps

# Ожидаемый результат:
# - zookeeper: Up
# - kafka: Up  
# - postgres-user: Up
# - postgres-order: Up
# - postgres-product: Up
# - postgres-notification: Up
```

#### Шаг 3: Запуск микросервисов

Откройте 4 терминала и запустите каждый сервис:

**Терминал 1 - User Service:**
```bash
cd user-service
mvn spring-boot:run
```

**Терминал 2 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

**Терминал 3 - Product Service:**
```bash
cd product-service
mvn spring-boot:run
```

**Терминал 4 - Notification Service:**
```bash
cd notification-service
mvn spring-boot:run
```

### Проверка запуска

```bash
# Проверка портов
sudo ss -tlnp | grep -E "808[1-4]"

# Ожидаемый результат:
# LISTEN 0 100 *:8081 *:* (User Service)
# LISTEN 0 100 *:8082 *:* (Order Service)  
# LISTEN 0 100 *:8083 *:* (Product Service)
# LISTEN 0 100 *:8084 *:* (Notification Service)
```

## 🧪 Тестирование

### 1. Базовое тестирование API

#### Тест 1: Создание продукта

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

**Ожидаемый результат:**
```json
{
  "id": 1,
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "stock": 10,
  "category": "Electronics",
  "createdAt": "2025-10-24T14:40:24.890506054",
  "updatedAt": null
}
```

#### Тест 2: Получение всех продуктов

```bash
curl -X GET http://localhost:8083/api/products
```

#### Тест 3: Создание заказа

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

#### Тест 4: Получение всех заказов

```bash
curl -X GET http://localhost:8082/api/orders
```

#### Тест 5: Создание уведомления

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

#### Тест 6: Получение всех уведомлений

```bash
curl -X GET http://localhost:8084/api/notifications
```

### 2. Тестирование Kafka событий

#### Проверка Kafka топиков

```bash
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```

**Ожидаемые топики:**
- `product-created`
- `order-created`
- `notification-created`
- `order-status-updated`

#### Просмотр событий в топике

```bash
# Просмотр событий создания заказов
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-created \
  --from-beginning \
  --timeout-ms 5000
```

### 3. Полный сценарий тестирования

```bash
#!/bin/bash
echo "🧪 Начинаем полное тестирование микросервисов..."

# 1. Создание продукта
echo "1️⃣ Создаем продукт..."
PRODUCT_RESPONSE=$(curl -s -X POST http://localhost:8083/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Smartphone",
    "description": "Latest smartphone",
    "price": 599.99,
    "stock": 5,
    "category": "Electronics"
  }')
echo "Продукт создан: $PRODUCT_RESPONSE"

# 2. Создание заказа
echo "2️⃣ Создаем заказ..."
ORDER_RESPONSE=$(curl -s -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "totalAmount": 599.99,
    "orderItems": [
      {
        "productId": 1,
        "quantity": 1,
        "price": 599.99
      }
    ]
  }')
echo "Заказ создан: $ORDER_RESPONSE"

# 3. Создание уведомления
echo "3️⃣ Создаем уведомление..."
NOTIFICATION_RESPONSE=$(curl -s -X POST http://localhost:8084/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "type": "ORDER",
    "title": "Order Created",
    "message": "Your order has been created successfully"
  }')
echo "Уведомление создано: $NOTIFICATION_RESPONSE"

# 4. Проверка всех данных
echo "4️⃣ Проверяем все данные..."
echo "Продукты:"
curl -s http://localhost:8083/api/products | jq .

echo "Заказы:"
curl -s http://localhost:8082/api/orders | jq .

echo "Уведомления:"
curl -s http://localhost:8084/api/notifications | jq .

echo "✅ Тестирование завершено!"
```

## 📡 API Endpoints

### User Service (http://localhost:8081)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/api/users` | Создание пользователя |
| GET | `/api/users/{id}` | Получение пользователя по ID |
| GET | `/api/users/email/{email}` | Получение пользователя по email |
| GET | `/api/users` | Получение всех пользователей |
| PUT | `/api/users/{id}` | Обновление пользователя |
| DELETE | `/api/users/{id}` | Удаление пользователя |

### Order Service (http://localhost:8082)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/api/orders` | Создание заказа |
| GET | `/api/orders/{id}` | Получение заказа по ID |
| GET | `/api/orders/user/{userId}` | Получение заказов пользователя |
| GET | `/api/orders` | Получение всех заказов |
| PUT | `/api/orders/{id}/status?status={status}` | Обновление статуса заказа |
| DELETE | `/api/orders/{id}` | Удаление заказа |

### Product Service (http://localhost:8083)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/api/products` | Создание продукта |
| GET | `/api/products/{id}` | Получение продукта по ID |
| GET | `/api/products` | Получение всех продуктов |
| GET | `/api/products/category/{category}` | Получение продуктов по категории |
| GET | `/api/products/search?name={name}` | Поиск продуктов по имени |
| PUT | `/api/products/{id}` | Обновление продукта |
| PUT | `/api/products/{id}/stock?stock={stock}` | Обновление количества на складе |
| DELETE | `/api/products/{id}` | Удаление продукта |

### Notification Service (http://localhost:8084)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/api/notifications` | Создание уведомления |
| GET | `/api/notifications/{id}` | Получение уведомления по ID |
| GET | `/api/notifications/user/{userId}` | Получение уведомлений пользователя |
| GET | `/api/notifications` | Получение всех уведомлений |
| PUT | `/api/notifications/{id}/status?status={status}` | Обновление статуса уведомления |
| DELETE | `/api/notifications/{id}` | Удаление уведомления |

## 🔄 Kafka Events

### События User Service

- `user-created` - создание пользователя
- `user-updated` - обновление пользователя  
- `user-deleted` - удаление пользователя

### События Order Service

- `order-created` - создание заказа
- `order-status-updated` - обновление статуса заказа
- `order-deleted` - удаление заказа

### События Product Service

- `product-created` - создание продукта
- `product-updated` - обновление продукта
- `product-stock-updated` - обновление количества на складе
- `product-deleted` - удаление продукта

### События Notification Service

- `notification-created` - создание уведомления
- `notification-status-updated` - обновление статуса уведомления
- `notification-deleted` - удаление уведомления

## 📊 Мониторинг

### 1. Проверка статуса сервисов

```bash
# Проверка Docker контейнеров
docker-compose ps

# Проверка портов
sudo ss -tlnp | grep -E "808[1-4]|543[6-9]|9092|2181"
```

### 2. Мониторинг Kafka

```bash
# Список топиков
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list

# Информация о топике
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic order-created

# Просмотр сообщений
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-created \
  --from-beginning
```

### 3. Мониторинг баз данных

```bash
# Подключение к базе данных пользователей
docker exec -it postgres-user psql -U user -d userdb

# Подключение к базе данных заказов
docker exec -it postgres-order psql -U order -d orderdb

# Подключение к базе данных продуктов
docker exec -it postgres-product psql -U product -d productdb

# Подключение к базе данных уведомлений
docker exec -it postgres-notification psql -U notification -d notificationdb
```

## 🔧 Устранение неполадок

### Проблема 1: Порт уже используется

**Ошибка:** `Port 8081 was already in use`

**Решение:**
```bash
# Найти процесс, использующий порт
sudo ss -tlnp | grep 8081

# Остановить процесс
sudo kill -9 <PID>

# Или изменить порт в application.yml
```

### Проблема 2: Kafka не подключается

**Ошибка:** `Connection refused to kafka:9092`

**Решение:**
```bash
# Проверить статус Kafka
docker-compose ps kafka

# Перезапустить Kafka
docker-compose restart kafka

# Проверить логи
docker-compose logs kafka
```

### Проблема 3: База данных недоступна

**Ошибка:** `Connection refused to postgres`

**Решение:**
```bash
# Проверить статус PostgreSQL
docker-compose ps postgres-user

# Перезапустить PostgreSQL
docker-compose restart postgres-user

# Проверить логи
docker-compose logs postgres-user
```

### Проблема 4: Ошибки десериализации Kafka

**Ошибка:** `ClassNotFoundException: com.microservices.order.dto.OrderDto`

**Решение:**
```bash
# Очистить Kafka топики
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --delete --topic order-created

# Перезапустить сервисы
```

### Проблема 5: Maven не может найти зависимости

**Ошибка:** `Could not resolve dependencies`

**Решение:**
```bash
# Очистить Maven кэш
mvn clean

# Пересобрать проект
mvn clean install -DskipTests

# Обновить зависимости
mvn dependency:resolve
```

## 🛑 Остановка проекта

### Остановка всех сервисов

```bash
# Использование скрипта
./stop.sh

# Или вручную
docker-compose down
```

### Полная очистка

```bash
# Остановка с удалением volumes
docker-compose down -v

# Удаление образов
docker-compose down --rmi all

# Очистка Docker
docker system prune -a
```

## 📚 Дополнительные ресурсы

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)

## 🤝 Поддержка

При возникновении проблем:

1. Проверьте логи сервисов
2. Убедитесь, что все порты свободны
3. Проверьте статус Docker контейнеров
4. Обратитесь к разделу "Устранение неполадок"

---

**Удачного тестирования! 🚀**
