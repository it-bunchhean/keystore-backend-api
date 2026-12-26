#!/usr/bin/env bash

set -e

APP_NAME="Keystore Backend"
PORT=8080

echo ""
echo "Starting $APP_NAME..."
echo "Port: $PORT"
echo ""

# Ensure gradle wrapper exists
if [[ ! -f "./gradlew" ]]; then 
    echo "Error: Gradle wrapper not found."
    exit 1
fi

# Ensure gradle wrapper is executable
chmod +x ./gradlew

# Run Spring Boot
./gradlew bootRun 
