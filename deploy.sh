#!/bin/bash

# ============================================================
# CakeCafe Spring Boot Deployment Script
# ============================================================

APP_NAME="cakecafe"
JAR_NAME="cakecafe-0.0.1-SNAPSHOT.jar"
LOG_DIR="/root/app/log"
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

# nohup으로 백그라운드 실행 (초기 기동 로그 확인을 위해 startup.log로 리다이렉트)
echo "Starting application... output redirected to $LOG_DIR/startup.log"
nohup java -jar "$JAR_PATH" > "$LOG_DIR/startup.log" 2>&1 &

echo "Deployment Successful!"
echo "1. Check Startup logs: tail -f $LOG_DIR/startup.log"
echo "2. Check Application logs: tail -f $LOG_DIR/application.log"
