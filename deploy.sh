#!/bin/bash

# ============================================================
# CakeCafe Spring Boot Deployment Script
# ============================================================

APP_NAME="cakecafe"
JAR_NAME="cakecafe-0.0.1-SNAPSHOT.jar"
LOG_DIR="./logs"
APP_DIR="/root/app" # 운영 환경에 맞춰 수정 가능

echo ">>> [1/4] Checking Log Directory..."
mkdir -p "$LOG_DIR" 2>/dev/null
if [ $? -ne 0 ]; then
    echo "Warning: Could not create $LOG_DIR. Permission denied?"
    echo "Please ensure the current user has permission to this path or run with sudo."
else
    echo "Log directory ready: $LOG_DIR"
    chmod 755 "$LOG_DIR" 2>/dev/null
fi

echo ">>> [2/4] Stopping existing process..."
CURRENT_PID=$(ps -ef | grep "$JAR_NAME" | grep -v grep | awk '{print $2}')

if [ -z "$CURRENT_PID" ]; then
    echo "No running process found."
else
    echo "Killing process $CURRENT_PID..."
    kill -9 "$CURRENT_PID"
    sleep 2
fi

echo ">>> [3/4] Building Application..."
chmod +x ./gradlew
./gradlew clean build -x test

if [ $? -ne 0 ]; then
    echo "Build Failed! Please check the errors."
    exit 1
fi

echo ">>> [4/4] Starting Application..."
JAR_PATH="./build/libs/$JAR_NAME"

if [ ! -f "$JAR_PATH" ]; then
    echo "Error: JAR file not found at $JAR_PATH"
    exit 1
fi

# nohup으로 백그라운드 실행 (로그는 Logback 설정에 따라 파일로 기록됨)
echo "Starting application... logs will be handled by Logback."
nohup java -Xms256m -Xmx1g -jar "$JAR_PATH" > /dev/null 2>&1 &

echo "Deployment Successful!"
echo "Check Application logs: tail -f $LOG_DIR/application.log"
