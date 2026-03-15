#!/bin/bash

# ============================================================
# CakeCafe Spring Boot Optimized Deployment Script
# ============================================================

APP_NAME="cakecafe"
JAR_NAME="cakecafe-0.0.1-SNAPSHOT.jar"
LOG_DIR="./logs"
HEALTH_CHECK_URL="http://localhost:8089/register" # 포트를 프로젝트 설정에 맞춰 수정

echo "[$(date +'%Y-%m-%d %H:%M:%S')] >>> [1/5] Checking environment..."
mkdir -p "$LOG_DIR" 2>/dev/null
chmod +x ./gradlew

echo "[$(date +'%Y-%m-%d %H:%M:%S')] >>> [2/5] Building Application (Before stopping current one)..."
./gradlew clean build -x test

if [ $? -ne 0 ]; then
    echo "Build Failed! Current application is still running. Aborting deployment."
    exit 1
fi

echo "[$(date +'%Y-%m-%d %H:%M:%S')] >>> [3/5] Gracefully stopping existing process..."
CURRENT_PID=$(ps -ef | grep "$JAR_NAME" | grep -v grep | awk '{print $2}')

if [ -z "$CURRENT_PID" ]; then
    echo "No running process found."
else
    echo "Sending SIGTERM to process $CURRENT_PID..."
    kill -15 "$CURRENT_PID"
    
    # 종료될 때까지 최대 10초 대기
    for i in {1..10}; do
        if ! ps -p "$CURRENT_PID" > /dev/null; then
            echo "Process stopped gracefully."
            break
        fi
        echo "Waiting for process to exit... ($i/10)"
        sleep 1
    done

    # 여전히 살아있으면 강제 종료
    if ps -p "$CURRENT_PID" > /dev/null; then
        echo "Process still running. Force killing (SIGKILL)..."
        kill -9 "$CURRENT_PID"
    fi
fi

echo "[$(date +'%Y-%m-%d %H:%M:%S')] >>> [4/5] Starting New Application version..."
JAR_PATH="./build/libs/$JAR_NAME"

if [ ! -f "$JAR_PATH" ]; then
    echo "Error: JAR file not found at $JAR_PATH"
    exit 1
fi

nohup java -Xms256m -Xmx1g -jar "$JAR_PATH" > /dev/null 2>&1 &
echo "Application startup initiated."

echo "[$(date +'%Y-%m-%d %H:%M:%S')] >>> [5/5] Health Checking..."
# 최대 30초 동안 앱이 떴는지 확인
for i in {1..30}; do
    STATUS_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$HEALTH_CHECK_URL")
    if [ "$STATUS_CODE" -eq 200 ] || [ "$STATUS_CODE" -eq 302 ]; then
        echo "Health Check Success! (HTTP $STATUS_CODE)"
        echo "Deployment Successful at $(date +'%Y-%m-%d %H:%M:%S')"
        echo "Please check the logs: tail -f $LOG_DIR/application.log"
        exit 0
    fi
    echo "Waiting for application startup... ($i/30)"
    sleep 2
done

echo "Deployment Warning: Application started but Health Check failed (Timeout)."
echo "Please check the logs: tail -f $LOG_DIR/application.log"
exit 1
