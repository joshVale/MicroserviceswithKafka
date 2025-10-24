# 📮 Postman Guide для тестирования микросервисов

Этот файл содержит инструкции по использованию Postman для тестирования API микросервисов.

## 🚀 Быстрый старт

### 1. Импорт коллекции

1. Откройте Postman
2. Нажмите **Import**
3. Выберите файл `postman-collection.json`
4. Нажмите **Import**

### 2. Импорт переменных окружения

1. В Postman перейдите в **Environments**
2. Нажмите **Import**
3. Выберите файл `postman-environment.json`
4. Нажмите **Import**
5. Выберите созданное окружение в выпадающем списке

### 3. Проверка подключения

Перед началом тестирования убедитесь, что все сервисы запущены:

```bash
# Проверка портов
sudo ss -tlnp | grep -E "808[1-4]"

# Ожидаемый результат:
# LISTEN 0 100 *:8081 *:* (User Service)
# LISTEN 0 100 *:8082 *:* (Order Service)  
# LISTEN 0 100 *:8083 *:* (Product Service)
# LISTEN 0 100 *:8084 *:* (Notification Service)
```

## 📋 Структура коллекции

### Product Service (8083)
- **Create Product** - создание продукта
- **Get All Products** - получение всех продуктов
- **Get Product by ID** - получение продукта по ID
- **Search Products by Category** - поиск по категории
- **Search Products by Name** - поиск по имени
- **Update Product** - обновление продукта
- **Update Product Stock** - обновление количества
- **Delete Product** - удаление продукта

### Order Service (8082)
- **Create Order** - создание заказа
- **Get All Orders** - получение всех заказов
- **Get Order by ID** - получение заказа по ID
- **Get Orders by User ID** - получение заказов пользователя
- **Update Order Status** - обновление статуса заказа
- **Delete Order** - удаление заказа

### Notification Service (8084)
- **Create Notification** - создание уведомления
- **Get All Notifications** - получение всех уведомлений
- **Get Notification by ID** - получение уведомления по ID
- **Get Notifications by User ID** - получение уведомлений пользователя
- **Update Notification Status** - обновление статуса уведомления
- **Delete Notification** - удаление уведомления

### User Service (8081)
- **Create User** - создание пользователя
- **Get All Users** - получение всех пользователей
- **Get User by ID** - получение пользователя по ID
- **Get User by Email** - получение пользователя по email
- **Update User** - обновление пользователя
- **Delete User** - удаление пользователя

## 🧪 Сценарии тестирования

### Сценарий 1: Полный цикл создания заказа

1. **Создание продукта**
   - Выполните `Product Service > Create Product`
   - Сохраните `id` продукта из ответа

2. **Создание пользователя**
   - Выполните `User Service > Create User`
   - Сохраните `id` пользователя из ответа

3. **Создание заказа**
   - Выполните `Order Service > Create Order`
   - Используйте сохраненные ID продукта и пользователя
   - Сохраните `id` заказа из ответа

4. **Создание уведомления**
   - Выполните `Notification Service > Create Notification`
   - Используйте сохраненный ID пользователя

5. **Проверка результатов**
   - Выполните `Get All Products` - должен содержать созданный продукт
   - Выполните `Get All Orders` - должен содержать созданный заказ
   - Выполните `Get All Notifications` - должно содержать созданное уведомление

### Сценарий 2: Тестирование поиска

1. **Создание нескольких продуктов**
   - Создайте продукты с разными категориями
   - Создайте продукты с похожими именами

2. **Тестирование поиска**
   - Выполните `Search Products by Category` с разными категориями
   - Выполните `Search Products by Name` с частичными именами

### Сценарий 3: Тестирование обновлений

1. **Обновление продукта**
   - Создайте продукт
   - Выполните `Update Product` с новыми данными
   - Проверьте изменения через `Get Product by ID`

2. **Обновление статуса заказа**
   - Создайте заказ
   - Выполните `Update Order Status` с новым статусом
   - Проверьте изменения через `Get Order by ID`

## 🔧 Настройка переменных

### Автоматические переменные

Коллекция использует следующие переменные:

- `{{user_service_url}}` - URL User Service (http://localhost:8081)
- `{{order_service_url}}` - URL Order Service (http://localhost:8082)
- `{{product_service_url}}` - URL Product Service (http://localhost:8083)
- `{{notification_service_url}}` - URL Notification Service (http://localhost:8084)

### Ручная настройка переменных

Если вы хотите изменить URL сервисов:

1. Откройте **Environments**
2. Выберите ваше окружение
3. Измените значения переменных
4. Сохраните изменения

## 📊 Мониторинг через Postman

### Проверка статуса сервисов

Создайте простой запрос для проверки каждого сервиса:

```http
GET {{user_service_url}}/actuator/health
GET {{order_service_url}}/actuator/health
GET {{product_service_url}}/actuator/health
GET {{notification_service_url}}/actuator/health
```

### Тестирование производительности

1. Выберите запрос
2. Перейдите в **Tests**
3. Добавьте тест для проверки времени ответа:

```javascript
pm.test("Response time is less than 1000ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(1000);
});
```

## 🐛 Отладка

### Общие проблемы

1. **Connection refused**
   - Проверьте, что сервисы запущены
   - Проверьте правильность URL в переменных окружения

2. **404 Not Found**
   - Проверьте правильность endpoint'ов
   - Убедитесь, что сервисы полностью запустились

3. **500 Internal Server Error**
   - Проверьте логи сервисов
   - Убедитесь, что базы данных доступны

### Просмотр логов

```bash
# Логи Docker контейнеров
docker-compose logs -f

# Логи конкретного сервиса
docker-compose logs -f kafka
docker-compose logs -f postgres-user
```

## 📈 Автоматизация тестирования

### Создание тестов

Добавьте в раздел **Tests** следующий код:

```javascript
// Проверка статуса ответа
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

// Проверка времени ответа
pm.test("Response time is less than 1000ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(1000);
});

// Проверка структуры JSON
pm.test("Response has required fields", function () {
    const jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('id');
});

// Сохранение ID для последующих запросов
if (pm.response.code === 200) {
    const jsonData = pm.response.json();
    pm.environment.set("product_id", jsonData.id);
}
```

### Запуск коллекции

1. Выберите коллекцию
2. Нажмите **Run**
3. Выберите запросы для выполнения
4. Нажмите **Run**

## 🎯 Лучшие практики

1. **Используйте переменные** для URL и повторяющихся значений
2. **Сохраняйте ID** созданных объектов для последующих запросов
3. **Добавляйте тесты** для автоматической проверки ответов
4. **Группируйте запросы** по функциональности
5. **Используйте описания** для документирования API

## 📚 Дополнительные ресурсы

- [Postman Documentation](https://learning.postman.com/)
- [API Testing Best Practices](https://blog.postman.com/api-testing-best-practices/)
- [Collection Runner](https://learning.postman.com/docs/running-collections/intro-to-collection-runs/)

---

**Удачного тестирования! 🚀**
