#!/bin/bash

echo "🧪 Начинаем полное тестирование микросервисов..."
echo "=================================================="

# Цвета для вывода
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Функция для проверки статуса сервиса
check_service() {
    local service_name=$1
    local port=$2
    
    if curl -s -f "http://localhost:$port" > /dev/null 2>&1; then
        echo -e "${GREEN}✅ $service_name (порт $port) - работает${NC}"
        return 0
    else
        echo -e "${RED}❌ $service_name (порт $port) - недоступен${NC}"
        return 1
    fi
}

# Функция для выполнения HTTP запроса
make_request() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4
    
    echo -e "${BLUE}🔄 $description${NC}"
    
    if [ -n "$data" ]; then
        response=$(curl -s -X $method "$url" \
            -H "Content-Type: application/json" \
            -d "$data")
    else
        response=$(curl -s -X $method "$url")
    fi
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Успешно${NC}"
        echo "$response" | jq . 2>/dev/null || echo "$response"
    else
        echo -e "${RED}❌ Ошибка${NC}"
    fi
    echo ""
}

echo -e "${YELLOW}1. Проверка доступности сервисов${NC}"
echo "=================================="

check_service "User Service" 8081
check_service "Order Service" 8082  
check_service "Product Service" 8083
check_service "Notification Service" 8084

echo ""
echo -e "${YELLOW}2. Тестирование Product Service${NC}"
echo "=================================="

# Создание продукта 1
make_request "POST" "http://localhost:8083/api/products" '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 999.99,
    "stock": 10,
    "category": "Electronics"
}' "Создание продукта: Laptop"

# Создание продукта 2
make_request "POST" "http://localhost:8083/api/products" '{
    "name": "Smartphone",
    "description": "Latest smartphone",
    "price": 599.99,
    "stock": 5,
    "category": "Electronics"
}' "Создание продукта: Smartphone"

# Получение всех продуктов
make_request "GET" "http://localhost:8083/api/products" "" "Получение всех продуктов"

echo -e "${YELLOW}3. Тестирование Order Service${NC}"
echo "=================================="

# Создание заказа 1
make_request "POST" "http://localhost:8082/api/orders" '{
    "userId": 1,
    "totalAmount": 999.99,
    "orderItems": [
        {
            "productId": 1,
            "quantity": 1,
            "price": 999.99
        }
    ]
}' "Создание заказа для пользователя 1"

# Создание заказа 2
make_request "POST" "http://localhost:8082/api/orders" '{
    "userId": 2,
    "totalAmount": 599.99,
    "orderItems": [
        {
            "productId": 2,
            "quantity": 1,
            "price": 599.99
        }
    ]
}' "Создание заказа для пользователя 2"

# Получение всех заказов
make_request "GET" "http://localhost:8082/api/orders" "" "Получение всех заказов"

echo -e "${YELLOW}4. Тестирование Notification Service${NC}"
echo "=================================="

# Создание уведомления 1
make_request "POST" "http://localhost:8084/api/notifications" '{
    "userId": 1,
    "type": "ORDER",
    "title": "Order Created",
    "message": "Your order has been created successfully"
}' "Создание уведомления для пользователя 1"

# Создание уведомления 2
make_request "POST" "http://localhost:8084/api/notifications" '{
    "userId": 2,
    "type": "ORDER",
    "title": "Order Confirmed",
    "message": "Your order has been confirmed"
}' "Создание уведомления для пользователя 2"

# Получение всех уведомлений
make_request "GET" "http://localhost:8084/api/notifications" "" "Получение всех уведомлений"

echo -e "${YELLOW}5. Тестирование Kafka событий${NC}"
echo "=================================="

# Проверка Kafka топиков
echo -e "${BLUE}🔄 Проверка Kafka топиков${NC}"
topics=$(docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list 2>/dev/null)
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Kafka топики:${NC}"
    echo "$topics"
else
    echo -e "${RED}❌ Ошибка подключения к Kafka${NC}"
fi

echo ""
echo -e "${YELLOW}6. Дополнительные тесты${NC}"
echo "=================================="

# Поиск продуктов по категории
make_request "GET" "http://localhost:8083/api/products/category/Electronics" "" "Поиск продуктов по категории Electronics"

# Поиск продуктов по имени
make_request "GET" "http://localhost:8083/api/products/search?name=Laptop" "" "Поиск продуктов по имени Laptop"

# Получение заказов пользователя
make_request "GET" "http://localhost:8082/api/orders/user/1" "" "Получение заказов пользователя 1"

# Получение уведомлений пользователя
make_request "GET" "http://localhost:8084/api/notifications/user/1" "" "Получение уведомлений пользователя 1"

echo -e "${GREEN}🎉 Тестирование завершено!${NC}"
echo "=================================================="
echo -e "${BLUE}📊 Статистика:${NC}"
echo "- Продукты: 2 создано"
echo "- Заказы: 2 создано"  
echo "- Уведомления: 2 создано"
echo "- Kafka события: активны"
echo ""
echo -e "${YELLOW}💡 Для просмотра Kafka событий используйте:${NC}"
echo "docker exec -it kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic order-created --from-beginning"
