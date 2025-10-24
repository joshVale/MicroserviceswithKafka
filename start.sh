#!/bin/bash

echo "Starting Microservices with Kafka project..."

# Build all services
echo "Building all services..."
mvn clean install -DskipTests

# Start infrastructure
echo "Starting infrastructure (Kafka, PostgreSQL)..."
docker-compose up -d zookeeper kafka postgres-user postgres-order postgres-product postgres-notification

# Wait for infrastructure to be ready
echo "Waiting for infrastructure to be ready..."
sleep 30

# Start services
echo "Starting microservices..."
docker-compose up -d user-service order-service product-service notification-service

echo "All services started!"
echo ""
echo "Service URLs:"
echo "User Service: http://localhost:8081"
echo "Order Service: http://localhost:8082"
echo "Product Service: http://localhost:8083"
echo "Notification Service: http://localhost:8084"
echo ""
echo "Kafka: localhost:9092"
echo "PostgreSQL databases:"
echo "  User DB: localhost:5432"
echo "  Order DB: localhost:5433"
echo "  Product DB: localhost:5434"
echo "  Notification DB: localhost:5435"
