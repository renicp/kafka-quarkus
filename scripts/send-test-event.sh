#!/bin/bash

# Script to send user events to Kafka

echo "Sending user event to users topic..."

if [ "$1" = "create" ]; then
    docker exec -i kafka kafka-console-producer.sh \
      --topic users \
      --bootstrap-server localhost:9092 < test-create-user.json
elif [ "$1" = "duplicate" ]; then
    docker exec -i kafka kafka-console-producer.sh \
      --topic users \
      --bootstrap-server localhost:9092 < test-duplicate-user.json
elif [ "$1" = "update" ]; then
    docker exec -i kafka kafka-console-producer.sh \
      --topic users \
      --bootstrap-server localhost:9092 < test-update-user.json
elif [ "$1" = "delete" ]; then
    docker exec -i kafka kafka-console-producer.sh \
      --topic users \
      --bootstrap-server localhost:9092 < test-delete-user.json
else
    echo "Usage: $0 [create|create2|duplicate|update|delete]"
    echo "  create    - Create John Doe"
    echo "  duplicate - Try to create duplicate John Doe (goes to DLQ)"
    echo "  update    - Update user ID 1"
    echo "  delete    - Delete user ID 1"
    exit 1
fi

echo "User event sent successfully!"
echo "Check users: curl http://localhost:8080/users"
