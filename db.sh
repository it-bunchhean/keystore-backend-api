#!/usr/bin/env bash

set -e

APP_NAME="Keystore Database"

if [[ -f .env ]]; then
    set -a
    source .env
    set +a
else
    echo "Error: .env file not found."
    exit 1
fi

echo ""
echo "Starting $APP_NAME..."
echo ""

docker exec -it "$DB_CONTAINER" \
    psql -U "$DB_USERNAME" -d "$DB_NAME"
