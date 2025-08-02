#!/bin/bash

echo "Creating Kafka topics..."

# Create main topic
docker exec kafka kafka-topics.sh --create --topic users --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

# Create dead letter queue topic
docker exec kafka kafka-topics.sh --create --topic users-dlq --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

echo "Topics created successfully!"
echo "Check topics: docker exec kafka kafka-topics.sh --list --bootstrap-server localhost:9092"